package br.com.nutrifit.repository;

import br.com.nutrifit.model.entity.PlanoAlimentar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanoAlimentarRepository extends JpaRepository<PlanoAlimentar, Long> {
    List<PlanoAlimentar> findByUsuarioId(Long usuarioId);
}
