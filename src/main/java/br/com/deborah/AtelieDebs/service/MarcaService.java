package br.com.deborah.AtelieDebs.service;

import br.com.deborah.AtelieDebs.dto.MarcaDTO;
import br.com.deborah.AtelieDebs.mapper.CustomModelMapper;
import br.com.deborah.AtelieDebs.model.Marca;
import br.com.deborah.AtelieDebs.repository.MarcaRepository;
import br.com.deborah.AtelieDebs.service.exceptions.MarcaHasCarrosException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    @Transactional(readOnly = true)
    public List<MarcaDTO> findAll() {
        List<Marca> marcas = marcaRepository.findAll();
        return marcas.stream()
                .map(this::convertToDtoWithCount)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<MarcaDTO> findById(Long id) {
        return marcaRepository.findById(id)
                .map(this::convertToDtoWithCount);
    }

    @Transactional
    public MarcaDTO save(MarcaDTO marcaDTO) {
        Marca marca = CustomModelMapper.parseObject(marcaDTO, Marca.class);
        marca = marcaRepository.save(marca);
        return convertToDtoWithCount(marca);
    }

    @Transactional
    public void deleteById(Long id) {
        Optional<Marca> marcaOptional = marcaRepository.findById(id);
        if (marcaOptional.isPresent()) {
            Marca marca = marcaOptional.get();
            if (marca.getCarros() != null && !marca.getCarros().isEmpty()) {
                throw new MarcaHasCarrosException("Não é possível excluir a marca '" + marca.getNome() + "' pois ela possui carros vinculados.");
            }
            marcaRepository.deleteById(id);
        } else {
            // Opcional: lançar uma exceção se a marca não for encontrada
            throw new IllegalArgumentException("Marca não encontrada com o ID: " + id);
        }
    }

    private MarcaDTO convertToDtoWithCount(Marca marca) {
        MarcaDTO dto = CustomModelMapper.parseObject(marca, MarcaDTO.class);
        if (marca.getCarros() != null) {
            dto.setQuantidadeCarros(marca.getCarros().size());
        } else {
            dto.setQuantidadeCarros(0);
        }
        return dto;
    }
}
