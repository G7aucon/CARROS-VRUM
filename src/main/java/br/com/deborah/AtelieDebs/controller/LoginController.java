package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.dto.ResetPasswordDTO;
import br.com.deborah.AtelieDebs.dto.ResetPasswordRequestDTO;
import br.com.deborah.AtelieDebs.exceptions.PasswordMismatchException;
import br.com.deborah.AtelieDebs.model.Usuario;
import br.com.deborah.AtelieDebs.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
public class LoginController {

    private final UsuarioService usuarioService;

    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/recuperacao-senha")
    public String recuperarSenhaForm(Model model) {
        if (!model.containsAttribute("resetPasswordRequestDTO")) {
            model.addAttribute("resetPasswordRequestDTO", new ResetPasswordRequestDTO());
        }
        return "recuperacao-senha";
    }

    @PostMapping("/recuperacao-senha")
    public String gerarTokenRecuperacao(@Valid @ModelAttribute("resetPasswordRequestDTO") ResetPasswordRequestDTO dto,
                                        BindingResult result,
                                        Model model) {
        if (result.hasErrors()) {
            return "recuperacao-senha";
        }

        try {
            String token = usuarioService.gerarTokenRecuperacaoSenha(dto.getEmail());
            String link = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/redefinir-senha")
                    .queryParam("token", token)
                    .toUriString();

            model.addAttribute("generatedToken", token);
            model.addAttribute("resetLink", link);
            model.addAttribute("emailInformado", dto.getEmail());
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "error.resetPasswordRequestDTO", e.getMessage());
        }

        return "recuperacao-senha";
    }

    @GetMapping("/redefinir-senha")
    public String redefinirSenhaForm(@RequestParam("token") String token, Model model) {
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorTokenValido(token);
            ResetPasswordDTO resetPasswordDTO = new ResetPasswordDTO();
            resetPasswordDTO.setToken(token);

            model.addAttribute("resetPasswordDTO", resetPasswordDTO);
            model.addAttribute("usuarioEmail", usuario.getEmail());
            return "redefinir-senha";
        } catch (IllegalArgumentException e) {
            return "redirect:/login?resetInvalid";
        }
    }

    @PostMapping("/redefinir-senha")
    public String redefinirSenha(@Valid @ModelAttribute("resetPasswordDTO") ResetPasswordDTO dto,
                                 BindingResult result,
                                 Model model) {
        if (result.hasErrors()) {
            adicionarEmailPorToken(dto.getToken(), model);
            return "redefinir-senha";
        }

        try {
            usuarioService.redefinirSenha(dto.getToken(), dto.getPassword(), dto.getConfirmPassword());
            return "redirect:/login?passwordResetSuccess";
        } catch (PasswordMismatchException e) {
            result.rejectValue("confirmPassword", "error.resetPasswordDTO", e.getMessage());
        } catch (IllegalArgumentException e) {
            result.reject("error.resetPasswordDTO", e.getMessage());
        }

        adicionarEmailPorToken(dto.getToken(), model);
        return "redefinir-senha";
    }

    private void adicionarEmailPorToken(String token, Model model) {
        if (token == null || token.isBlank()) {
            return;
        }

        try {
            Usuario usuario = usuarioService.buscarUsuarioPorTokenValido(token);
            model.addAttribute("usuarioEmail", usuario.getEmail());
        } catch (IllegalArgumentException ignored) {
            model.addAttribute("usuarioEmail", null);
        }
    }
}
