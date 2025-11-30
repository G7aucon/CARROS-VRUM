package br.com.deborah.AtelieDebs.repository;

import br.com.deborah.AtelieDebs.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Long> {
}
