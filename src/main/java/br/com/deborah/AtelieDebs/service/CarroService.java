package br.com.deborah.AtelieDebs.service;

import br.com.deborah.AtelieDebs.dto.MarcaDTO;
import br.com.deborah.AtelieDebs.dto.CarroDTO;
import br.com.deborah.AtelieDebs.dto.CarroFormPageDTO;
import br.com.deborah.AtelieDebs.dto.CarroListPageDTO;
import br.com.deborah.AtelieDebs.mapper.CustomModelMapper;
import br.com.deborah.AtelieDebs.model.Marca;
import br.com.deborah.AtelieDebs.model.Carro;
import br.com.deborah.AtelieDebs.repository.MarcaRepository;
import br.com.deborah.AtelieDebs.repository.CarroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarroService {

    @Autowired
    private CarroRepository carroRepository;

    @Autowired
    private MarcaRepository marcaRepository; // Ainda necessário para o método save

    @Autowired
    private MarcaService marcaService; // Injetando MarcaService

    @Transactional(readOnly = true)
    public CarroListPageDTO findAll(String modelo, Long marcaId, Pageable pageable) {
        Page<Carro> paginaDeCarrosEntity;
        boolean hasModelo = modelo != null && !modelo.trim().isEmpty();
        boolean hasMarca = marcaId != null;

        if (hasModelo && hasMarca) {
            paginaDeCarrosEntity = carroRepository.findByModeloContainingIgnoreCaseAndMarcaId(modelo, marcaId, pageable);
        } else if (hasModelo) {
            paginaDeCarrosEntity = carroRepository.findByModeloContainingIgnoreCase(modelo, pageable);
        } else if (hasMarca) {
            paginaDeCarrosEntity = carroRepository.findByMarcaId(marcaId, pageable);
        } else {
            paginaDeCarrosEntity = carroRepository.findAll(pageable);
        }

        Page<CarroDTO> paginaDeCarrosDTO = paginaDeCarrosEntity.map(carro -> CustomModelMapper.parseObject(carro, CarroDTO.class));

        List<MarcaDTO> todasMarcas = marcaService.findAll();
        String nomeMarcaFiltro = null;
        if (marcaId != null) {
            Optional<MarcaDTO> marcaFiltro = marcaService.findById(marcaId);
            if (marcaFiltro.isPresent()) {
                nomeMarcaFiltro = marcaFiltro.get().getNome();
            }
        }

        return new CarroListPageDTO(paginaDeCarrosDTO, modelo, marcaId, nomeMarcaFiltro, todasMarcas);
    }

    @Transactional(readOnly = true)
    public Optional<CarroDTO> findById(Long id) {
        return carroRepository.findById(id)
                .map(carro -> CustomModelMapper.parseObject(carro, CarroDTO.class));
    }

    @Transactional
    public CarroDTO save(CarroDTO carroDTO) {
        Carro carro = CustomModelMapper.parseObject(carroDTO, Carro.class);

        if (carroDTO.getMarcaId() != null) {
            Marca marca = marcaRepository.findById(carroDTO.getMarcaId())
                    .orElseThrow(() -> new RuntimeException("Marca não encontrada com id: " + carroDTO.getMarcaId()));
            carro.setMarca(marca);
        }

        Carro carroSalvo = carroRepository.save(carro);
        return CustomModelMapper.parseObject(carroSalvo, CarroDTO.class);
    }

    @Transactional
    public void deleteById(Long id) {
        carroRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CarroFormPageDTO prepareCarroForm(Long id) {
        CarroDTO carroDTO = new CarroDTO();
        if (id != null) {
            carroDTO = findById(id)
                    .orElseThrow(() -> new RuntimeException("Carro não encontrado com id: " + id));
        }
        List<MarcaDTO> marcas = marcaService.findAll();
        return new CarroFormPageDTO(carroDTO, marcas);
    }
}
