package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.Meta;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import br.com.nutrifit.service.MetaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/metas")
public class MetaController {

    private final MetaService metaService;
    private final UsuarioRepository usuarioRepository;

    public MetaController(MetaService metaService, UsuarioRepository usuarioRepository) {
        this.metaService = metaService;
        this.usuarioRepository = usuarioRepository;
    }

    @InitBinder
    public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new org.springframework.beans.propertyeditors.StringTrimmerEditor(true));
        binder.registerCustomEditor(Double.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Double.class, true));
        binder.registerCustomEditor(java.time.LocalDate.class, new java.beans.PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                } else {
                    try {
                        setValue(java.time.LocalDate.parse(text));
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
        model.addAttribute("metas", metaService.buscarPorUsuario(activeUser.getId()));

        Meta novaMeta = new Meta();
        novaMeta.setUsuario(activeUser);
        model.addAttribute("meta", novaMeta);

        return "metas";
    }

    @PostMapping
    public String salvar(@RequestParam("userId") Long userId, 
                         @Valid @ModelAttribute("meta") Meta meta, 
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
            model.addAttribute("metas", metaService.buscarPorUsuario(activeUser.getId()));
            return "metas";
        }

        meta.setUsuario(activeUser);
        metaService.salvar(meta);

        return "redirect:/metas?userId=" + activeUser.getId();
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable("id") Long id, @RequestParam("userId") Long userId, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);
        
        // Se for cliente, valida que a meta pertence a ele antes de deletar
        Meta meta = metaService.buscarPorId(id);
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            if (meta == null || !meta.getUsuario().getId().equals(loggedUser.getId())) {
                return "redirect:/metas?userId=" + loggedUser.getId();
            }
        }
        
        metaService.deletar(id);
        return "redirect:/metas?userId=" + activeUser.getId();
    }
}
