package br.com.nutrifit.controller;

import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @InitBinder
    public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new org.springframework.beans.propertyeditors.StringTrimmerEditor(true));
        binder.registerCustomEditor(Double.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Double.class, true));
        binder.registerCustomEditor(Integer.class, new org.springframework.beans.propertyeditors.CustomNumberEditor(Integer.class, true));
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

    // O antigo endpoint /usuarios agora apenas redireciona para a home
    @GetMapping("/usuarios")
    public String listar(HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        return "redirect:/?userId=" + loggedUser.getId();
    }

    // Tela de cadastro pública
    @GetMapping("/cadastro")
    public String exibirCadastro(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogado") != null) {
            Usuario logged = (Usuario) session.getAttribute("usuarioLogado");
            return "redirect:/?userId=" + logged.getId();
        }
        model.addAttribute("usuario", new Usuario());
        return "cadastro";
    }

    // Processamento do cadastro público
    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult bindingResult, Model model, HttpSession session) {
        if (bindingResult.hasErrors()) {
            return "cadastro";
        }
        try {
            // O tipo de usuário é forçado para CLIENTE por padrão no cadastro público
            usuario.setTipoUsuario(br.com.nutrifit.model.entity.TipoUsuario.CLIENTE);
            Usuario salvo = usuarioService.salvar(usuario);
            // Faz login automático após o cadastro
            session.setAttribute("usuarioLogado", salvo);
            return "redirect:/usuarios/editar/" + salvo.getId() + "?novo=true";
        } catch (RegraNegocioException e) {
            bindingResult.reject("global", e.getMessage());
            return "cadastro";
        }
    }

    @GetMapping("/usuarios/deletar/{id}")
    public String deletar(@PathVariable("id") Long id, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        // Apenas o próprio usuário ou um ADMIN pode excluir
        if (!loggedUser.getId().equals(id) && loggedUser.getTipoUsuario() != br.com.nutrifit.model.entity.TipoUsuario.ADMIN) {
            return "redirect:/?userId=" + loggedUser.getId();
        }
        
        usuarioService.deletar(id);
        
        // Se o usuário deletou a própria conta, encerra a sessão
        if (loggedUser.getId().equals(id)) {
            session.invalidate();
            return "redirect:/login";
        }
        
        return "redirect:/";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String exibirEdicao(@PathVariable("id") Long id, Model model, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        // Apenas o próprio usuário ou um ADMIN/NUTRICIONISTA pode editar
        if (!loggedUser.getId().equals(id) && 
            loggedUser.getTipoUsuario() != br.com.nutrifit.model.entity.TipoUsuario.ADMIN &&
            loggedUser.getTipoUsuario() != br.com.nutrifit.model.entity.TipoUsuario.NUTRICIONISTA) {
            return "redirect:/usuarios/editar/" + loggedUser.getId();
        }

        Usuario usuario = usuarioService.buscarPorId(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("loggedUser", loggedUser);
        return "usuario-editar";
    }

    @PostMapping("/usuarios/editar/{id}")
    public String salvarEdicao(@PathVariable("id") Long id, @Valid @ModelAttribute("usuario") Usuario usuario, BindingResult bindingResult, Model model, HttpSession session) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        // Apenas o próprio usuário ou um ADMIN/NUTRICIONISTA pode editar
        if (!loggedUser.getId().equals(id) && 
            loggedUser.getTipoUsuario() != br.com.nutrifit.model.entity.TipoUsuario.ADMIN &&
            loggedUser.getTipoUsuario() != br.com.nutrifit.model.entity.TipoUsuario.NUTRICIONISTA) {
            return "redirect:/";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("loggedUser", loggedUser);
            return "usuario-editar";
        }
        try {
            Usuario atualizado = usuarioService.atualizar(id, usuario);
            // Se o usuário atualizou os próprios dados, atualiza na sessão também
            if (loggedUser.getId().equals(id)) {
                session.setAttribute("usuarioLogado", atualizado);
            }
        } catch (RegraNegocioException e) {
            bindingResult.reject("global", e.getMessage());
            model.addAttribute("loggedUser", loggedUser);
            return "usuario-editar";
        }
        return "redirect:/?userId=" + id;
    }
}
