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
    private static final long TOKEN_EXPIRACAO_MINUTOS = 30;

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

    public String gerarTokenRecuperacaoSenha(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Não existe usuário cadastrado com este email."));

        String token = UUID.randomUUID().toString();
        usuario.setResetToken(token);
        usuario.setResetTokenExpiracao(LocalDateTime.now().plusMinutes(TOKEN_EXPIRACAO_MINUTOS));
        usuarioRepository.save(usuario);

        return token;
    }

    public Usuario validarTokenRecuperacaoSenha(String token) {
        Usuario usuario = usuarioRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido para recuperação de senha."));

        if (usuario.getResetTokenExpiracao() == null || usuario.getResetTokenExpiracao().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expirado. Solicite uma nova recuperação de senha.");
        }

        return usuario;
    }

    public void redefinirSenha(String token, String novaSenha, String confirmarSenha) {
        if (novaSenha == null || novaSenha.length() < 6) {
            throw new IllegalArgumentException("A nova senha deve ter no mínimo 6 caracteres.");
        }

        if (!novaSenha.equals(confirmarSenha)) {
            throw new PasswordMismatchException("As senhas não coincidem.");
        }

        Usuario usuario = validarTokenRecuperacaoSenha(token);
        usuario.setPassword(passwordEncoder.encode(novaSenha));
        usuario.setResetToken(null);
        usuario.setResetTokenExpiracao(null);
        usuarioRepository.save(usuario);
    }
}
