package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.dto.UsuarioDTO;
import br.com.deborah.AtelieDebs.service.UsuarioService;
import br.com.deborah.AtelieDebs.exceptions.EmailAlreadyExistsException;
import br.com.deborah.AtelieDebs.exceptions.PasswordMismatchException;
import br.com.deborah.AtelieDebs.exceptions.UsernameAlreadyExistsException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/novo")
    public String novoUsuario(Model model) {
        model.addAttribute("usuarioDTO", new UsuarioDTO());
        return "usuario-form";
    }

    @PostMapping("/salvar")
    public String salvarUsuario(@Valid @ModelAttribute("usuarioDTO") UsuarioDTO usuarioDTO,
                                BindingResult result,
                                Model model) {
        if (result.hasErrors()) {
            return "usuario-form";
        }

        try {
            usuarioService.salvarUsuario(usuarioDTO);
        } catch (PasswordMismatchException e) {
            result.rejectValue("confirmPassword", "error.usuarioDTO", e.getMessage());
            return "usuario-form";
        } catch (UsernameAlreadyExistsException e) {
            result.rejectValue("username", "error.usuarioDTO", e.getMessage());
            return "usuario-form";
        } catch (EmailAlreadyExistsException e) {
            result.rejectValue("email", "error.usuarioDTO", e.getMessage());
            return "usuario-form";
        }

        return "redirect:/login?success";
    }
}
