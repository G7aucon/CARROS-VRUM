package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.dto.MarcaDTO;
import br.com.deborah.AtelieDebs.service.MarcaService;
import br.com.deborah.AtelieDebs.service.exceptions.MarcaHasCarrosException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/marcas")
public class MarcaController {

    @Autowired
    private MarcaService marcaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("marcas", marcaService.findAll());
        return "marcas/listar";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("marcaDTO", new MarcaDTO());
        return "marcas/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("marcaDTO") MarcaDTO marcaDTO,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("marcaDTO", marcaDTO);
            return "marcas/formulario";
        }
        marcaService.save(marcaDTO);
        return "redirect:/marcas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        marcaService.findById(id).ifPresent(marcaDTO -> {
            model.addAttribute("marcaDTO", marcaDTO);
        });
        return "marcas/formulario";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            marcaService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Marca excluída com sucesso!");
        } catch (MarcaHasCarrosException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/marcas";
    }
}
