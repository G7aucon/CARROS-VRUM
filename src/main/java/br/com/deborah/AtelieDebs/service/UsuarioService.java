package br.com.deborah.AtelieDebs.service;

import br.com.deborah.AtelieDebs.dto.UsuarioDTO;
import br.com.deborah.AtelieDebs.exceptions.EmailAlreadyExistsException;
import br.com.deborah.AtelieDebs.exceptions.PasswordMismatchException;
import br.com.deborah.AtelieDebs.exceptions.UsernameAlreadyExistsException;
import br.com.deborah.AtelieDebs.mapper.CustomModelMapper;
import br.com.deborah.AtelieDebs.model.Usuario;
import br.com.deborah.AtelieDebs.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UsuarioService {

    private static final long TOKEN_EXPIRATION_MINUTES = 30;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UsuarioDTO salvarUsuario(UsuarioDTO usuarioDTO) {
        if (!usuarioDTO.getPassword().equals(usuarioDTO.getConfirmPassword())) {
            throw new PasswordMismatchException("As senhas não coincidem.");
        }

        if (usuarioRepository.findByUsername(usuarioDTO.getUsername()).isPresent()) {
            throw new UsernameAlreadyExistsException("Este nome de usuário já está em uso.");
        }
        if (usuarioRepository.findByEmail(usuarioDTO.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Este email já está em uso.");
        }

        Usuario novoUsuario = CustomModelMapper.parseObject(usuarioDTO, Usuario.class);

        novoUsuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));
        novoUsuario.setEnabled(true);

        Usuario usuarioSalvo = usuarioRepository.save(novoUsuario);

        return CustomModelMapper.parseObject(usuarioSalvo, UsuarioDTO.class);
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nenhum usuário foi encontrado com este email."));
    }

    public String gerarTokenRecuperacaoSenha(String email) {
        Usuario usuario = buscarUsuarioPorEmail(email);
        String token = UUID.randomUUID().toString();

        usuario.setPasswordResetToken(token);
        usuario.setPasswordResetTokenExpiracao(LocalDateTime.now().plusMinutes(TOKEN_EXPIRATION_MINUTES));
        usuarioRepository.save(usuario);

        return token;
    }

    public Usuario buscarUsuarioPorTokenValido(String token) {
        Usuario usuario = usuarioRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token de recuperação inválido."));

        if (usuario.getPasswordResetTokenExpiracao() == null
                || usuario.getPasswordResetTokenExpiracao().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("O token de recuperação expirou. Solicite um novo link.");
        }

        return usuario;
    }

    public void redefinirSenha(String token, String novaSenha, String confirmacaoSenha) {
        if (novaSenha == null || novaSenha.isBlank()) {
            throw new IllegalArgumentException("A nova senha é obrigatória.");
        }
        if (novaSenha.length() < 6) {
            throw new IllegalArgumentException("A nova senha deve ter no mínimo 6 caracteres.");
        }
        if (!novaSenha.equals(confirmacaoSenha)) {
            throw new PasswordMismatchException("As senhas não coincidem.");
        }

        Usuario usuario = buscarUsuarioPorTokenValido(token);
        usuario.setPassword(passwordEncoder.encode(novaSenha));
        usuario.setPasswordResetToken(null);
        usuario.setPasswordResetTokenExpiracao(null);
        usuarioRepository.save(usuario);
    }
}
