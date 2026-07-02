package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.Treino;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.TreinoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TreinoService {

    private final TreinoRepository treinoRepository;
    private final UsuarioService usuarioService;

    public TreinoService(TreinoRepository treinoRepository, UsuarioService usuarioService) {
        this.treinoRepository = treinoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Treino> listarTodos() {
        return treinoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Treino buscarPorId(Long id) {
        return treinoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Treino não encontrado com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Treino> buscarPorUsuario(Long usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return treinoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Treino salvar(Treino treino) {
        if (treino.getUsuario() != null && treino.getUsuario().getId() != null) {
            Usuario usuario = usuarioService.buscarPorId(treino.getUsuario().getId());
            treino.setUsuario(usuario);
        } else {
            throw new RegraNegocioException("É necessário associar um usuário ao treino.");
        }

        validarTreino(treino);

        return treinoRepository.save(treino);
    }

    @Transactional
    public Treino atualizar(Long id, Treino treinoAtualizado) {
        Treino treinoExistente = buscarPorId(id);

        validarTreino(treinoAtualizado);

        treinoExistente.setNome(treinoAtualizado.getNome());
        treinoExistente.setDescricao(treinoAtualizado.getDescricao());
        treinoExistente.setFrequenciaSemanal(treinoAtualizado.getFrequenciaSemanal());

        return treinoRepository.save(treinoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Treino treino = buscarPorId(id);
        treinoRepository.delete(treino);
    }

    private void validarTreino(Treino treino) {
        if (treino.getFrequenciaSemanal() != null && (treino.getFrequenciaSemanal() < 1 || treino.getFrequenciaSemanal() > 7)) {
            throw new RegraNegocioException("A frequência semanal de treino deve ser entre 1 e 7 dias.");
        }
    }
}
