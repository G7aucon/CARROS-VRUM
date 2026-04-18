package br.com.deborah.AtelieDebs.service;

import br.com.deborah.AtelieDebs.dto.UsuarioDTO;
import br.com.deborah.AtelieDebs.mapper.CustomModelMapper;
import br.com.deborah.AtelieDebs.model.Usuario;
import br.com.deborah.AtelieDebs.repository.UsuarioRepository;
import br.com.deborah.AtelieDebs.exceptions.EmailAlreadyExistsException;
import br.com.deborah.AtelieDebs.exceptions.PasswordMismatchException;
import br.com.deborah.AtelieDebs.exceptions.UsernameAlreadyExistsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UsuarioService {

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

    public Optional<String> gerarTokenRecuperacao(String email) {
        return usuarioRepository.findByEmail(email)
                .map(usuario -> {
                    String token = UUID.randomUUID().toString();
                    usuario.setResetToken(token);
                    usuario.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
                    usuarioRepository.save(usuario);
                    return token;
                });
    }

    public boolean isTokenRecuperacaoValido(String token) {
        return usuarioRepository.findByResetToken(token)
                .map(usuario -> usuario.getResetTokenExpiry() != null
                        && usuario.getResetTokenExpiry().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    public void redefinirSenha(String token, String novaSenha, String confirmarSenha) {
        if (!novaSenha.equals(confirmarSenha)) {
            throw new PasswordMismatchException("As senhas não coincidem.");
        }

        Usuario usuario = usuarioRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido para redefinição de senha."));

        if (usuario.getResetTokenExpiry() == null || usuario.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expirado. Solicite uma nova recuperação de senha.");
        }

        usuario.setPassword(passwordEncoder.encode(novaSenha));
        usuario.setResetToken(null);
        usuario.setResetTokenExpiry(null);
        usuarioRepository.save(usuario);
    }
}
