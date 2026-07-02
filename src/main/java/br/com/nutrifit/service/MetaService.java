package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.Meta;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.MetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MetaService {

    private final MetaRepository metaRepository;
    private final UsuarioService usuarioService;

    public MetaService(MetaRepository metaRepository, UsuarioService usuarioService) {
        this.metaRepository = metaRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Meta> listarTodos() {
        return metaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Meta buscarPorId(Long id) {
        return metaRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Meta não encontrada com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Meta> buscarPorUsuario(Long usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return metaRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Meta salvar(Meta meta) {
        if (meta.getUsuario() != null && meta.getUsuario().getId() != null) {
            Usuario usuario = usuarioService.buscarPorId(meta.getUsuario().getId());
            meta.setUsuario(usuario);
        } else {
            throw new RegraNegocioException("É necessário associar um usuário à meta.");
        }

        validarMeta(meta);

        return metaRepository.save(meta);
    }

    @Transactional
    public Meta atualizar(Long id, Meta metaAtualizada) {
        Meta metaExistente = buscarPorId(id);

        validarMeta(metaAtualizada);

        metaExistente.setDescricao(metaAtualizada.getDescricao());
        metaExistente.setTipoMeta(metaAtualizada.getTipoMeta());
        metaExistente.setValorAlvo(metaAtualizada.getValorAlvo());
        metaExistente.setValorAtual(metaAtualizada.getValorAtual());
        metaExistente.setDataLimite(metaAtualizada.getDataLimite());
        metaExistente.setStatus(metaAtualizada.getStatus());

        return metaRepository.save(metaExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Meta meta = buscarPorId(id);
        metaRepository.delete(meta);
    }

    private void validarMeta(Meta meta) {
        if (meta.getValorAlvo() == null || meta.getValorAlvo() < 0.0) {
            throw new RegraNegocioException("O valor alvo da meta não pode ser negativo ou nulo.");
        }
        if (meta.getValorAtual() != null && meta.getValorAtual() < 0.0) {
            throw new RegraNegocioException("O valor atual da meta não pode ser negativo.");
        }
        if (meta.getDataLimite() != null && meta.getDataLimite().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data limite da meta não pode ser no passado.");
        }
    }
}
