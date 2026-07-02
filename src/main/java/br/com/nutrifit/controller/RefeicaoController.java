package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.PlanoAlimentar;
import br.com.nutrifit.model.entity.Refeicao;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import br.com.nutrifit.service.PlanoAlimentarService;
import br.com.nutrifit.service.RefeicaoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/refeicoes")
public class RefeicaoController {

    private final RefeicaoService refeicaoService;
    private final PlanoAlimentarService planoAlimentarService;
    private final UsuarioRepository usuarioRepository;

    public RefeicaoController(RefeicaoService refeicaoService, 
                              PlanoAlimentarService planoAlimentarService, 
                              UsuarioRepository usuarioRepository) {
        this.refeicaoService = refeicaoService;
        this.planoAlimentarService = planoAlimentarService;
        this.usuarioRepository = usuarioRepository;
    }

    @InitBinder
    public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new org.springframework.beans.propertyeditors.StringTrimmerEditor(true));
        binder.registerCustomEditor(Integer.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Integer.class, true));
        binder.registerCustomEditor(Double.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Double.class, true));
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

        PlanoAlimentar plano = obterOuCriarPlanoPadrao(activeUser);
        model.addAttribute("refeicoes", refeicaoService.buscarPorPlanoAlimentar(plano.getId()));

        Refeicao novaRefeicao = new Refeicao();
        novaRefeicao.setPlanoAlimentar(plano);
        model.addAttribute("refeicao", novaRefeicao);

        model.addAttribute("diasSemana", java.util.List.of("SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"));
        model.addAttribute("periodos", java.util.List.of("CAFE", "ALMOCO", "LANCHE", "JANTAR"));

        return "refeicoes";
    }

    @PostMapping
    public String salvar(@RequestParam("userId") Long userId, 
                         @Valid @ModelAttribute("refeicao") Refeicao refeicao, 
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
            PlanoAlimentar plano = obterOuCriarPlanoPadrao(activeUser);
            model.addAttribute("refeicoes", refeicaoService.buscarPorPlanoAlimentar(plano.getId()));
            model.addAttribute("diasSemana", java.util.List.of("SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"));
            model.addAttribute("periodos", java.util.List.of("CAFE", "ALMOCO", "LANCHE", "JANTAR"));
            return "refeicoes";
        }

        PlanoAlimentar plano = obterOuCriarPlanoPadrao(activeUser);
        refeicao.setPlanoAlimentar(plano);
        refeicaoService.salvar(refeicao);

        return "redirect:/refeicoes?userId=" + activeUser.getId();
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable("id") Long id, @RequestParam("userId") Long userId, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        Usuario activeUser = obterUsuarioAtivo(userId, loggedUser);
        
        Refeicao refeicao = refeicaoService.buscarPorId(id);
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            if (refeicao == null || !refeicao.getPlanoAlimentar().getUsuario().getId().equals(loggedUser.getId())) {
                return "redirect:/refeicoes?userId=" + loggedUser.getId();
            }
        }
        
        refeicaoService.deletar(id);
        return "redirect:/refeicoes?userId=" + activeUser.getId();
    }

    private PlanoAlimentar obterOuCriarPlanoPadrao(Usuario usuario) {
        List<PlanoAlimentar> planos = planoAlimentarService.buscarPorUsuario(usuario.getId());
        if (!planos.isEmpty()) {
            return planos.get(0);
        }
        PlanoAlimentar plano = new PlanoAlimentar();
        plano.setUsuario(usuario);
        plano.setNome("Plano de " + usuario.getNome().split(" ")[0]);
        plano.setObjetivo("Bem-estar");
        plano.setDataInicio(LocalDate.now());
        plano.setCaloriasDiariasAlvo(usuario.getMetaCalorias() != null ? usuario.getMetaCalorias() : 2000);
        return planoAlimentarService.salvar(plano);
    }
}
