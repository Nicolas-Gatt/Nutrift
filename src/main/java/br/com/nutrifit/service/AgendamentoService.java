package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.Agendamento;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final UsuarioService usuarioService;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, UsuarioService usuarioService) {
        this.agendamentoRepository = agendamentoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Agendamento buscarPorId(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Agendamento não encontrado com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Agendamento> buscarPorUsuario(Long usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return agendamentoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Agendamento salvar(Agendamento agendamento) {
        if (agendamento.getUsuario() != null && agendamento.getUsuario().getId() != null) {
            Usuario usuario = usuarioService.buscarPorId(agendamento.getUsuario().getId());
            agendamento.setUsuario(usuario);
        } else {
            throw new RegraNegocioException("É necessário associar um usuário ao agendamento.");
        }

        validarAgendamento(agendamento);

        return agendamentoRepository.save(agendamento);
    }

    @Transactional
    public Agendamento atualizar(Long id, Agendamento agendamentoAtualizado) {
        Agendamento agendamentoExistente = buscarPorId(id);

        validarAgendamento(agendamentoAtualizado);

        agendamentoExistente.setDataHora(agendamentoAtualizado.getDataHora());
        agendamentoExistente.setStatus(agendamentoAtualizado.getStatus());
        agendamentoExistente.setMotivo(agendamentoAtualizado.getMotivo());
        agendamentoExistente.setObservacoes(agendamentoAtualizado.getObservacoes());

        return agendamentoRepository.save(agendamentoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Agendamento agendamento = buscarPorId(id);
        agendamentoRepository.delete(agendamento);
    }

    private void validarAgendamento(Agendamento agendamento) {
        if (agendamento.getDataHora() == null) {
            throw new RegraNegocioException("A data e hora do agendamento são obrigatórias.");
        }
        
        // Regra de Negócio: Não permite agendamento no passado
        if (agendamento.getDataHora().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("O agendamento não pode ser realizado em data/hora retroativa (no passado).");
        }
    }
}
