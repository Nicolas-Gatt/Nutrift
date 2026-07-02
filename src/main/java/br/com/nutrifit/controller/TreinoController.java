package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.Treino;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import br.com.nutrifit.service.TreinoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/treinos")
public class TreinoController {

    private final TreinoService treinoService;
    private final UsuarioRepository usuarioRepository;

    public TreinoController(TreinoService treinoService, UsuarioRepository usuarioRepository) {
        this.treinoService = treinoService;
        this.usuarioRepository = usuarioRepository;
    }

    @InitBinder
    public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new org.springframework.beans.propertyeditors.StringTrimmerEditor(true));
        binder.registerCustomEditor(Integer.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Integer.class, true));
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
        model.addAttribute("treinos", treinoService.buscarPorUsuario(activeUser.getId()));

        Treino novoTreino = new Treino();
        novoTreino.setUsuario(activeUser);
        model.addAttribute("treino", novoTreino);

        return "treinos";
    }

    @PostMapping
    public String salvar(@RequestParam("userId") Long userId, 
                         @Valid @ModelAttribute("treino") Treino treino, 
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
            model.addAttribute("treinos", treinoService.buscarPorUsuario(activeUser.getId()));
            return "treinos";
        }

        treino.setUsuario(activeUser);
        treinoService.salvar(treino);

        return "redirect:/treinos?userId=" + activeUser.getId();
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable("id") Long id, @RequestParam("userId") Long userId, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);
        
        // Se for cliente, valida que o treino pertence a ele antes de deletar
        Treino treino = treinoService.buscarPorId(id);
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            if (treino == null || !treino.getUsuario().getId().equals(loggedUser.getId())) {
                return "redirect:/treinos?userId=" + loggedUser.getId();
            }
        }
        
        treinoService.deletar(id);
        return "redirect:/treinos?userId=" + activeUser.getId();
    }
}
