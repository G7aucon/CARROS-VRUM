package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/recuperacao-senha")
    public String exibirRecuperacaoSenha() {
        return "recuperacao-senha";
    }

    @PostMapping("/recuperacao-senha")
    public String processarRecuperacaoSenha(@RequestParam("email") String email,
                                            Model model) {
        try {
            String token = usuarioService.gerarTokenRecuperacaoSenha(email);
            String linkRecuperacao = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/redefinir-senha")
                    .queryParam("token", token)
                    .toUriString();

            model.addAttribute("sucesso", "Token de recuperação gerado com sucesso.");
            model.addAttribute("token", token);
            model.addAttribute("linkRecuperacao", linkRecuperacao);
            model.addAttribute("emailInformado", email);
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
        }

        return "recuperacao-senha";
    }

    @GetMapping("/redefinir-senha")
    public String exibirRedefinicaoSenha(@RequestParam(value = "token", required = false) String token,
                                         Model model) {
        if (token == null || token.isBlank()) {
            return "redirect:/login?tokenInvalido";
        }

        try {
            usuarioService.validarTokenRecuperacaoSenha(token);
            model.addAttribute("token", token);
            return "redefinir-senha";
        } catch (IllegalArgumentException e) {
            return "redirect:/login?tokenInvalido";
        }
    }

    @PostMapping("/redefinir-senha")
    public String processarRedefinicaoSenha(@RequestParam("token") String token,
                                            @RequestParam("password") String password,
                                            @RequestParam("confirmPassword") String confirmPassword,
                                            Model model) {
        try {
            usuarioService.redefinirSenha(token, password, confirmPassword);
            return "redirect:/login?senhaRedefinida";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("token", token);
            return "redefinir-senha";
        }
    }
}
