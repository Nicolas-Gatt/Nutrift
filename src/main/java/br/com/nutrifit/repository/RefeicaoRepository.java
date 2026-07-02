package br.com.nutrifit.repository;

import br.com.nutrifit.model.entity.Refeicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefeicaoRepository extends JpaRepository<Refeicao, Long> {
    List<Refeicao> findByPlanoAlimentarId(Long planoAlimentarId);
}
