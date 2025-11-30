package br.com.deborah.AtelieDebs.controller;

import br.com.deborah.AtelieDebs.dto.CarroDTO;
import br.com.deborah.AtelieDebs.dto.CarroFormPageDTO;
import br.com.deborah.AtelieDebs.dto.CarroListPageDTO;
import br.com.deborah.AtelieDebs.service.CarroService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/carros")
public class CarroController {

    @Autowired
    private CarroService carroService;

    @GetMapping
    public String listar(@RequestParam(required = false) String modelo,
                         @RequestParam(required = false) Long marcaId,
                         @PageableDefault(size = 5) Pageable pageable,
                         Model model) {
        CarroListPageDTO pageData = carroService.findAll(modelo, marcaId, pageable);
        model.addAttribute("pageData", pageData);
        return "carros/listar";
    }

    @GetMapping("/novo")
    public String novoCarro(Model model) {
        CarroFormPageDTO formData = carroService.prepareCarroForm(null);
        model.addAttribute("formData", formData);
        model.addAttribute("carroDTO", formData.getCarroDTO());
        model.addAttribute("marcas", formData.getMarcas()); // Adiciona a lista de marcas
        return "carros/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("carroDTO") CarroDTO carroDTO,
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            // Em caso de erro, precisamos repopular o formData e as marcas para o formulário
            CarroFormPageDTO formData = carroService.prepareCarroForm(carroDTO.getId());
            formData.setCarroDTO(carroDTO); // Mantém os dados preenchidos pelo usuário
            model.addAttribute("formData", formData);
            model.addAttribute("marcas", formData.getMarcas()); // Adiciona a lista de marcas
            return "carros/formulario";
        }
        carroService.save(carroDTO);
        return "redirect:/carros";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        CarroFormPageDTO formData = carroService.prepareCarroForm(id);
        model.addAttribute("formData", formData);
        model.addAttribute("carroDTO", formData.getCarroDTO());
        model.addAttribute("marcas", formData.getMarcas()); // Adiciona a lista de marcas
        return "carros/formulario";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        carroService.deleteById(id);
        return "redirect:/carros";
    }
}
