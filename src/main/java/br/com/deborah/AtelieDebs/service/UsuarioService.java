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
}
