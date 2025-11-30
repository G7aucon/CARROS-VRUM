package br.com.deborah.AtelieDebs.dto;

import java.util.List;

public class CarroFormPageDTO {
    private CarroDTO carroDTO;
    private List<MarcaDTO> marcas;

    public CarroFormPageDTO(CarroDTO carroDTO, List<MarcaDTO> marcas) {
        this.carroDTO = carroDTO;
        this.marcas = marcas;
    }

    public CarroDTO getCarroDTO() {
        return carroDTO;
    }

    public void setCarroDTO(CarroDTO carroDTO) {
        this.carroDTO = carroDTO;
    }

    public List<MarcaDTO> getMarcas() {
        return marcas;
    }

    public void setMarcas(List<MarcaDTO> marcas) {
        this.marcas = marcas;
    }
}
