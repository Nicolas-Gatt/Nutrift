package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.PlanoAlimentar;
import br.com.nutrifit.model.entity.Refeicao;
import br.com.nutrifit.repository.RefeicaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RefeicaoService {

    private final RefeicaoRepository refeicaoRepository;
    private final PlanoAlimentarService planoAlimentarService;

    public RefeicaoService(RefeicaoRepository refeicaoRepository, PlanoAlimentarService planoAlimentarService) {
        this.refeicaoRepository = refeicaoRepository;
        this.planoAlimentarService = planoAlimentarService;
    }

    @Transactional(readOnly = true)
    public List<Refeicao> listarTodos() {
        return refeicaoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Refeicao buscarPorId(Long id) {
        return refeicaoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Refeição não encontrada com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Refeicao> buscarPorPlanoAlimentar(Long planoAlimentarId) {
        planoAlimentarService.buscarPorId(planoAlimentarId);
        return refeicaoRepository.findByPlanoAlimentarId(planoAlimentarId);
    }

    @Transactional
    public Refeicao salvar(Refeicao refeicao) {
        if (refeicao.getPlanoAlimentar() != null && refeicao.getPlanoAlimentar().getId() != null) {
            PlanoAlimentar plano = planoAlimentarService.buscarPorId(refeicao.getPlanoAlimentar().getId());
            refeicao.setPlanoAlimentar(plano);
        } else {
            throw new RegraNegocioException("É necessário associar um plano alimentar à refeição.");
        }

        validarNutrientes(refeicao);

        return refeicaoRepository.save(refeicao);
    }

    @Transactional
    public Refeicao atualizar(Long id, Refeicao refeicaoAtualizada) {
        Refeicao refeicaoExistente = buscarPorId(id);

        validarNutrientes(refeicaoAtualizada);

        refeicaoExistente.setNome(refeicaoAtualizada.getNome());
        refeicaoExistente.setHorario(refeicaoAtualizada.getHorario());
        refeicaoExistente.setDescricao(refeicaoAtualizada.getDescricao());
        refeicaoExistente.setCalorias(refeicaoAtualizada.getCalorias());
        refeicaoExistente.setProteinas(refeicaoAtualizada.getProteinas());
        refeicaoExistente.setCarboidratos(refeicaoAtualizada.getCarboidratos());
        refeicaoExistente.setGorduras(refeicaoAtualizada.getGorduras());

        return refeicaoRepository.save(refeicaoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Refeicao refeicao = buscarPorId(id);
        refeicaoRepository.delete(refeicao);
    }

    private void validarNutrientes(Refeicao refeicao) {
        if (refeicao.getCalorias() != null && refeicao.getCalorias() < 0) {
            throw new RegraNegocioException("A quantidade de calorias não pode ser negativa.");
        }
        if (refeicao.getProteinas() != null && refeicao.getProteinas() < 0.0) {
            throw new RegraNegocioException("A quantidade de proteínas não pode ser negativa.");
        }
        if (refeicao.getCarboidratos() != null && refeicao.getCarboidratos() < 0.0) {
            throw new RegraNegocioException("A quantidade de carboidratos não pode ser negativa.");
        }
        if (refeicao.getGorduras() != null && refeicao.getGorduras() < 0.0) {
            throw new RegraNegocioException("A quantidade de gorduras não pode ser negativa.");
        }
    }
}
