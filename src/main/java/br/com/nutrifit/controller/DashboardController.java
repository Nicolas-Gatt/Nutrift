package br.com.nutrifit.controller;

import br.com.nutrifit.model.entity.PlanoAlimentar;
import br.com.nutrifit.model.entity.Refeicao;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DashboardController {

    private final UsuarioRepository usuarioRepository;

    public DashboardController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/")
    public String index(@RequestParam(value = "userId", required = false) Long userId, HttpSession session, Model model) {
        Usuario loggedUser = (Usuario) session.getAttribute("usuarioLogado");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        // Se for CLIENTE e não preencheu as informações físicas básicas, redireciona para preencher
        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE &&
            (loggedUser.getPesoAtual() == null || loggedUser.getAltura() == null || loggedUser.getPesoMeta() == null)) {
            return "redirect:/usuarios/editar/" + loggedUser.getId() + "?novo=true";
        }
        
        model.addAttribute("loggedUser", loggedUser);

        List<Usuario> list;
        Usuario activeUser;

        if (loggedUser.getTipoUsuario() == br.com.nutrifit.model.entity.TipoUsuario.CLIENTE) {
            // Cliente só vê a si mesmo
            list = List.of(loggedUser);
            activeUser = loggedUser;
        } else {
            // Admin e Nutricionista veem todos os clientes
            list = usuarioRepository.findAll();
            if (userId != null) {
                activeUser = usuarioRepository.findById(userId).orElse(null);
            } else {
                activeUser = loggedUser; // default para si mesmo
            }
            if (activeUser == null && !list.isEmpty()) {
                activeUser = list.get(0);
            }
        }

        model.addAttribute("usuarios", list);
        model.addAttribute("totalClientes", (long) list.size());
        model.addAttribute("activeUser", activeUser);

        // Calcular IMC
        double imc = 0.0;
        String imcClassificacao = "N/A";
        if (activeUser != null && activeUser.getPesoAtual() != null && activeUser.getAltura() != null && activeUser.getAltura() > 0) {
            double peso = activeUser.getPesoAtual();
            double altura = activeUser.getAltura();
            imc = peso / (altura * altura);

            if (imc < 18.5) {
                imcClassificacao = "Abaixo do peso";
            } else if (imc < 25) {
                imcClassificacao = "Normal";
            } else if (imc < 30) {
                imcClassificacao = "Sobrepeso";
            } else {
                imcClassificacao = "Obesidade";
            }
        }
        model.addAttribute("imc", activeUser == null || activeUser.getPesoAtual() == null ? "N/A" : String.format("%.1f", imc));
        model.addAttribute("imcClassificacao", imcClassificacao);

        // Calcular calorias consumidas e obter lista de refeições
        int totalCalorias = 0;
        java.util.List<Refeicao> activeUserRefeicoes = new java.util.ArrayList<>();
        if (activeUser != null && activeUser.getPlanosAlimentares() != null) {
            for (PlanoAlimentar plano : activeUser.getPlanosAlimentares()) {
                if (plano.getRefeicoes() != null) {
                    for (Refeicao ref : plano.getRefeicoes()) {
                        if (ref.getCalorias() != null) {
                            totalCalorias += ref.getCalorias();
                        }
                        activeUserRefeicoes.add(ref);
                    }
                }
            }
        }
        model.addAttribute("caloriasConsumidas", totalCalorias);
        model.addAttribute("refeicoes", activeUserRefeicoes);

        // Obter metas de Água do perfil
        double aguaAlvo = activeUser != null && activeUser.getMetaAgua() != null ? activeUser.getMetaAgua() : 2000.0;
        double aguaAtual = 0.0;
        if (activeUser != null && activeUser.getMetas() != null) {
            for (br.com.nutrifit.model.entity.Meta m : activeUser.getMetas()) {
                if ("Água".equalsIgnoreCase(m.getTipoMeta()) || "Agua".equalsIgnoreCase(m.getTipoMeta())) {
                    aguaAlvo = m.getValorAlvo();
                    aguaAtual = m.getValorAtual();
                    break;
                }
            }
        }
        model.addAttribute("aguaAlvo", (int) aguaAlvo);
        model.addAttribute("aguaAtual", (int) aguaAtual);
        int aguaPct = aguaAlvo > 0 ? (int) ((aguaAtual / aguaAlvo) * 100) : 0;
        model.addAttribute("aguaPct", Math.min(aguaPct, 100));

        // Obter meta de Calorias
        double calAlvo = activeUser != null && activeUser.getMetaCalorias() != null ? activeUser.getMetaCalorias() : 2000.0;
        if (activeUser != null && activeUser.getMetas() != null) {
            for (br.com.nutrifit.model.entity.Meta m : activeUser.getMetas()) {
                if ("Calorias".equalsIgnoreCase(m.getTipoMeta())) {
                    calAlvo = m.getValorAlvo();
                    break;
                }
            }
        }
        model.addAttribute("calAlvo", (int) calAlvo);
        int calPct = calAlvo > 0 ? (int) (((double) totalCalorias / calAlvo) * 100) : 0;
        model.addAttribute("calPct", Math.min(calPct, 100));

        // Gerar Projeção Mensal de Peso
        java.time.LocalDate now = java.time.LocalDate.now();
        String[] monthNames = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};
        java.util.List<String> projectionMonths = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            java.time.LocalDate mDate = now.plusMonths(i);
            projectionMonths.add(monthNames[mDate.getMonthValue() - 1]);
        }

        double pesoAtual = activeUser != null && activeUser.getPesoAtual() != null ? activeUser.getPesoAtual() : 70.0;
        double pesoMeta = activeUser != null && activeUser.getPesoMeta() != null ? activeUser.getPesoMeta() : pesoAtual;
        
        java.util.List<Double> projectedWeights = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            double weight;
            if (pesoAtual == pesoMeta) {
                // Se não há meta definida ou é igual, simula uma oscilação ou manutenção saudável leve
                weight = pesoAtual - (i * 0.2); // manutenção com leve perda simulada para demonstração
            } else {
                // Interpolação linear em direção à meta
                weight = pesoAtual + (pesoMeta - pesoAtual) * (i / 5.0);
            }
            projectedWeights.add(Math.round(weight * 10.0) / 10.0); // 1 casa decimal
        }

        int[] xCoords = {58, 175, 292, 408, 525, 641};
        java.util.List<Integer> yCoords = new java.util.ArrayList<>();
        
        double maxW = projectedWeights.stream().max(Double::compare).orElse(70.0);
        double minW = projectedWeights.stream().min(Double::compare).orElse(70.0);
        double diff = maxW - minW;
        
        for (int i = 0; i < 6; i++) {
            double w = projectedWeights.get(i);
            int y;
            if (diff == 0) {
                y = 150;
            } else {
                y = (int) (240 - ((w - minW) / diff) * 160);
            }
            yCoords.add(y);
        }

        // Build smooth Cubic Bezier path
        StringBuilder pathBuilder = new StringBuilder("M ");
        pathBuilder.append(xCoords[0]).append(",").append(yCoords.get(0));
        for (int i = 0; i < 5; i++) {
            int x1 = xCoords[i];
            int y1 = yCoords.get(i);
            int x2 = xCoords[i+1];
            int y2 = yCoords.get(i+1);
            
            int cp1x = x1 + (x2 - x1) / 3;
            int cp1y = y1;
            int cp2x = x1 + 2 * (x2 - x1) / 3;
            int cp2y = y2;
            
            pathBuilder.append(" C ")
                       .append(cp1x).append(",").append(cp1y).append(" ")
                       .append(cp2x).append(",").append(cp2y).append(" ")
                       .append(x2).append(",").append(y2);
        }
        String svgPath = pathBuilder.toString();
        String svgAreaPath = svgPath + " L " + xCoords[5] + ",280 L " + xCoords[0] + ",280 Z";

        java.util.List<java.util.Map<String, Object>> chartPoints = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            java.util.Map<String, Object> point = new java.util.HashMap<>();
            point.put("month", projectionMonths.get(i));
            point.put("weight", projectedWeights.get(i));
            point.put("x", xCoords[i]);
            point.put("y", yCoords.get(i));
            point.put("labelY", yCoords.get(i) - 15); // Posição do texto acima do círculo
            chartPoints.add(point);
        }
        
        model.addAttribute("chartPoints", chartPoints);
        model.addAttribute("svgPath", svgPath);
        model.addAttribute("svgAreaPath", svgAreaPath);

        model.addAttribute("diasSemana", java.util.List.of("SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"));
        model.addAttribute("periodos", java.util.List.of("CAFE", "ALMOCO", "LANCHE", "JANTAR"));

        return "dashboard";
    }


    @GetMapping("/planejamento")
    public String planejamento() {
        return "redirect:/";
    }
}
