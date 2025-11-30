package br.com.deborah.AtelieDebs.repository;

import br.com.deborah.AtelieDebs.model.Carro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarroRepository extends JpaRepository<Carro, Long> {
    Page<Carro> findByModeloContainingIgnoreCase(String modelo, Pageable pageable);
    Page<Carro> findByMarcaId(Long marcaId, Pageable pageable);
    Page<Carro> findByModeloContainingIgnoreCaseAndMarcaId(String modelo, Long marcaId, Pageable pageable);
}