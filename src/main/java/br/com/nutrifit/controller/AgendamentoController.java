package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.Agendamento;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import br.com.nutrifit.service.AgendamentoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;
    private final UsuarioRepository usuarioRepository;

    public AgendamentoController(AgendamentoService agendamentoService, UsuarioRepository usuarioRepository) {
        this.agendamentoService = agendamentoService;
        this.usuarioRepository = usuarioRepository;
    }

    @InitBinder
    public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new org.springframework.beans.propertyeditors.StringTrimmerEditor(true));
        binder.registerCustomEditor(java.time.LocalDateTime.class, new java.beans.PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                } else {
                    try {
                        setValue(java.time.LocalDateTime.parse(text));
                    } catch (Exception e) {
                        setValue(null);
                    }
                }
            }
        });
    }

    private Usuario obterUsuarioAtivo(Long userId, Usuario loggedUser) {
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            return loggedUser;
        }
        if (userId != null) {
            return usuarioRepository.findById(userId).orElse(loggedUser);
        }
        return loggedUser;
    }

    @GetMapping
    public String listar(@RequestParam(value = "userId", required = false) Long userId, HttpSession session, Model model) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("loggedUser", loggedUser);

        List<Usuario> list;
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            list = List.of(loggedUser);
        } else {
            list = usuarioRepository.findAll();
        }

        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);
        model.addAttribute("usuarios", list);
        model.addAttribute("activeUser", activeUser);
        model.addAttribute("agendamentos", agendamentoService.buscarPorUsuario(activeUser.getId()));

        Agendamento novoAgendamento = new Agendamento();
        novoAgendamento.setUsuario(activeUser);
        model.addAttribute("agendamento", novoAgendamento);

        return "agendamentos";
    }

    @PostMapping
    public String salvar(@RequestParam("userId") Long userId, 
                         @Valid @ModelAttribute("agendamento") Agendamento agendamento, 
                         BindingResult bindingResult, 
                         HttpSession session,
                         Model model) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);

        if (bindingResult.hasErrors()) {
            List<Usuario> list;
            if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
                list = List.of(loggedUser);
            } else {
                list = usuarioRepository.findAll();
            }
            model.addAttribute("loggedUser", loggedUser);
            model.addAttribute("usuarios", list);
            model.addAttribute("activeUser", activeUser);
            model.addAttribute("agendamentos", agendamentoService.buscarPorUsuario(activeUser.getId()));
            return "agendamentos";
        }

        try {
            agendamento.setUsuario(activeUser);
            agendamentoService.salvar(agendamento);
        } catch (Exception e) {
            bindingResult.rejectValue("dataHora", "dataHora.invalida", e.getMessage());
            List<Usuario> list;
            if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
                list = List.of(loggedUser);
            } else {
                list = usuarioRepository.findAll();
            }
            model.addAttribute("loggedUser", loggedUser);
            model.addAttribute("usuarios", list);
            model.addAttribute("activeUser", activeUser);
            model.addAttribute("agendamentos", agendamentoService.buscarPorUsuario(activeUser.getId()));
            return "agendamentos";
        }

        return "redirect:/agendamentos?userId=" + activeUser.getId();
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable("id") Long id, @RequestParam("userId") Long userId, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);
        
        // Se for cliente, valida que o agendamento pertence a ele antes de deletar
        Agendamento agendamento = agendamentoService.buscarPorId(id);
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            if (agendamento == null || !agendamento.getUsuario().getId().equals(loggedUser.getId())) {
                return "redirect:/agendamentos?userId=" + loggedUser.getId();
            }
        }
        
        agendamentoService.deletar(id);
        return "redirect:/agendamentos?userId=" + activeUser.getId();
    }
}
