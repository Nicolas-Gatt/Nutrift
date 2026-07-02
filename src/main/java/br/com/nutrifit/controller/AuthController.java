package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        // Se o usuário já estiver logado, redireciona para o dashboard
        if (session.getAttribute("usuarioLogado") != null) {
            Usuario logged = (Usuario) session.getAttribute("usuarioLogado");
            return "redirect:/?userId=" + logged.getId();
        }
        return "login";
    }

    @PostMapping("/login")
    public String realizarLogin(@RequestParam("email") String email,
                                @RequestParam("senha") String senha,
                                HttpSession session,
                                Model model) {
        Usuario usuario = usuarioService.autenticar(email, senha);
        if (usuario != null) {
            session.setAttribute("usuarioLogado", usuario);
            return "redirect:/?userId=" + usuario.getId();
        }
        model.addAttribute("error", "E-mail ou senha inválidos.");
        model.addAttribute("email", email);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
