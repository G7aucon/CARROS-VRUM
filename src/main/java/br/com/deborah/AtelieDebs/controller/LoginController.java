package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.exceptions.PasswordMismatchException;
import br.com.deborah.AtelieDebs.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String telaRecuperacaoSenha() {
        return "recuperacao-senha";
    }

    @PostMapping("/recuperacao-senha")
    public String enviarRecuperacaoSenha(@RequestParam("email") String email,
                                         HttpServletRequest request,
                                         Model model) {
        model.addAttribute("email", email);
        String appUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");

        usuarioService.gerarTokenRecuperacao(email).ifPresentOrElse(token -> {
            String linkRecuperacao = appUrl + "/redefinir-senha?token=" + token;
            model.addAttribute("tokenGerado", token);
            model.addAttribute("linkRecuperacao", linkRecuperacao);
            model.addAttribute("tokenCriado", true);
        }, () -> model.addAttribute("emailInvalido", true));

        return "recuperacao-senha";
    }

    @GetMapping("/redefinir-senha")
    public String telaRedefinirSenha(@RequestParam("token") String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("tokenValido", usuarioService.isTokenRecuperacaoValido(token));
        return "redefinir-senha";
    }

    @PostMapping("/redefinir-senha")
    public String redefinirSenha(@RequestParam("token") String token,
                                 @RequestParam("novaSenha") String novaSenha,
                                 @RequestParam("confirmarSenha") String confirmarSenha,
                                 RedirectAttributes redirectAttributes) {
        try {
            usuarioService.redefinirSenha(token, novaSenha, confirmarSenha);
            redirectAttributes.addFlashAttribute("senhaRedefinidaComSucesso", true);
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erroRedefinicao", ex.getMessage());
            return "redirect:/redefinir-senha?token=" + token;
        }
    }
}
