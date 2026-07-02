package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.PlanoAlimentar;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.PlanoAlimentarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanoAlimentarService {

    private final PlanoAlimentarRepository planoAlimentarRepository;
    private final UsuarioService usuarioService;

    public PlanoAlimentarService(PlanoAlimentarRepository planoAlimentarRepository, UsuarioService usuarioService) {
        this.planoAlimentarRepository = planoAlimentarRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<PlanoAlimentar> listarTodos() {
        return planoAlimentarRepository.findAll();
    }

    @Transactional(readOnly = true)
    public PlanoAlimentar buscarPorId(Long id) {
        return planoAlimentarRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Plano Alimentar não encontrado com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<PlanoAlimentar> buscarPorUsuario(Long usuarioId) {
        // Valida se o usuário existe
        usuarioService.buscarPorId(usuarioId);
        return planoAlimentarRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public PlanoAlimentar salvar(PlanoAlimentar planoAlimentar) {
        validarDatas(planoAlimentar);
        
        // Garante que o usuário associado existe
        if (planoAlimentar.getUsuario() != null && planoAlimentar.getUsuario().getId() != null) {
            Usuario usuario = usuarioService.buscarPorId(planoAlimentar.getUsuario().getId());
            planoAlimentar.setUsuario(usuario);
        } else {
            throw new RegraNegocioException("É necessário associar um usuário ao plano alimentar.");
        }

        return planoAlimentarRepository.save(planoAlimentar);
    }

    @Transactional
    public PlanoAlimentar atualizar(Long id, PlanoAlimentar planoAlimentarAtualizado) {
        PlanoAlimentar planoExistente = buscarPorId(id);
        
        validarDatas(planoAlimentarAtualizado);

        planoExistente.setNome(planoAlimentarAtualizado.getNome());
        planoExistente.setObjetivo(planoAlimentarAtualizado.getObjetivo());
        planoExistente.setDataInicio(planoAlimentarAtualizado.getDataInicio());
        planoExistente.setDataFim(planoAlimentarAtualizado.getDataFim());
        planoExistente.setCaloriasDiariasAlvo(planoAlimentarAtualizado.getCaloriasDiariasAlvo());

        return planoAlimentarRepository.save(planoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        PlanoAlimentar plano = buscarPorId(id);
        planoAlimentarRepository.delete(plano);
    }

    private void validarDatas(PlanoAlimentar plano) {
        if (plano.getDataInicio() == null) {
            throw new RegraNegocioException("A data de início do plano alimentar é obrigatória.");
        }
        if (plano.getDataFim() != null && plano.getDataFim().isBefore(plano.getDataInicio())) {
            throw new RegraNegocioException("A data de término do plano não pode ser anterior à data de início.");
        }
    }
}
