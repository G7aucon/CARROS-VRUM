package br.com.deborah.AtelieDebs.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public class CarroListPageDTO {
    private Page<CarroDTO> paginaDeCarros;
    private String modelo;
    private Long marcaId;
    private String nomeMarcaFiltro;
    private List<MarcaDTO> marcas;

    // Construtor
    public CarroListPageDTO(Page<CarroDTO> paginaDeCarros, String modelo, Long marcaId, String nomeMarcaFiltro, List<MarcaDTO> marcas) {
        this.paginaDeCarros = paginaDeCarros;
        this.modelo = modelo;
        this.marcaId = marcaId;
        this.nomeMarcaFiltro = nomeMarcaFiltro;
        this.marcas = marcas;
    }

    // Getters
    public Page<CarroDTO> getPaginaDeCarros() {
        return paginaDeCarros;
    }

    public String getModelo() {
        return modelo;
    }

    public Long getMarcaId() {
        return marcaId;
    }

    public String getNomeMarcaFiltro() {
        return nomeMarcaFiltro;
    }

    public List<MarcaDTO> getMarcas() {
        return marcas;
    }

    // Setters (se necessário, mas para um DTO de retorno, getters são geralmente suficientes)
    public void setPaginaDeCarros(Page<CarroDTO> paginaDeCarros) {
        this.paginaDeCarros = paginaDeCarros;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setMarcaId(Long marcaId) {
        this.marcaId = marcaId;
    }

    public void setNomeMarcaFiltro(String nomeMarcaFiltro) {
        this.nomeMarcaFiltro = nomeMarcaFiltro;
    }

    public void setMarcas(List<MarcaDTO> marcas) {
        this.marcas = marcas;
    }
}
