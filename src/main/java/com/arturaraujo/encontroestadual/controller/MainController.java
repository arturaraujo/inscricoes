package com.arturaraujo.encontroestadual.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.arturaraujo.encontroestadual.model.Usuario;
import com.arturaraujo.encontroestadual.repository.UsuarioRepository;
import com.arturaraujo.encontroestadual.service.InscricaoService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private InscricaoService inscricaoService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @GetMapping("/")
    public String index(HttpSession session) {
        session.removeAttribute("usuario");
        return "index";
    }
    
    @PostMapping("/entrar")
    public String entrar(@RequestParam String nome, HttpSession session, Model model) {
        if (nome == null || nome.trim().isEmpty()) {
            model.addAttribute("error", "Nome é obrigatório");
            return "index";
        }
        
        Optional<Usuario> usuarioExistente = usuarioRepository.findByNome(nome);
        Usuario usuario;
        
        if (usuarioExistente.isPresent()) {
            usuario = usuarioExistente.get();
        } else {
            usuario = new Usuario(nome);
            usuarioRepository.save(usuario);
        }
        
        // Define o usuário na sessão
        session.setAttribute("usuario", usuario.getNome());
        return "redirect:/listagem";
    }
    
    @GetMapping("/listagem")
    public String listagem(HttpSession session, Model model) {
        String usuario = (String) session.getAttribute("usuario");
        if (usuario == null || usuario.isEmpty()) {
            return "redirect:/";
        }
        
        model.addAttribute("usuario", usuario);
        model.addAttribute("inscricoesPorLetra", inscricaoService.getInscricoesAgrupadasPorLetra());
        return "listagem";
    }
    
    @GetMapping("/confirmadas")
    public String confirmadas(HttpSession session, Model model,
                            @RequestParam(defaultValue = "data") String ordenar) {
        String usuario = (String) session.getAttribute("usuario");
        if (usuario == null || usuario.isEmpty()) {
            return "redirect:/";
        }
        
        model.addAttribute("usuario", usuario);
        
        if ("nome".equals(ordenar)) {
            model.addAttribute("inscricoes", inscricaoService.getInscricoesConfirmadasPorNome());
        } else {
            model.addAttribute("inscricoes", inscricaoService.getInscricoesConfirmadasPorData());
        }
        
        model.addAttribute("ordenar", ordenar);
        return "confirmadas";
    }
    
    @GetMapping("/por-cidade")
    public String porCidade(HttpSession session, Model model) {
        String usuario = (String) session.getAttribute("usuario");
        if (usuario == null || usuario.isEmpty()) {
            return "redirect:/";
        }
        
        model.addAttribute("usuario", usuario);
        model.addAttribute("inscricoesPorCidade", inscricaoService.getInscricoesAgrupadasPorCidade());
        return "por-cidade";
    }
    
    /*@PostMapping("/confirmar/{id}")
    @ResponseBody
    public String confirmar(@PathVariable Long id, HttpSession session) {
        String usuario = (String) session.getAttribute("usuario");
        inscricaoService.confirmarInscricao(id, usuario);
        
        // Notificar via WebSocket
        messagingTemplate.convertAndSend("/topic/inscricoes", "atualizar");
        
        return "OK";
    }*/
    
    @PostMapping("/confirmar/{id}")
    @ResponseBody
    public String confirmar(@PathVariable Long id, HttpSession session) {
        String usuario = (String) session.getAttribute("usuario");
        inscricaoService.confirmarInscricao(id, usuario);
        
        // Notificar via WebSocket com dados específicos
        Map<String, Object> message = new HashMap<>();
        message.put("action", "remover");
        message.put("inscricaoId", id);
        message.put("usuario", usuario);
        message.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/inscricoes", message);
        
        return "OK";
    }
    
    @PostMapping("/desfazer/{id}")
    @ResponseBody
    public String desfazer(@PathVariable Long id, HttpSession session) {
        String usuario = (String) session.getAttribute("usuario");
        inscricaoService.desfazerConfirmacao(id, usuario);
        return "OK";
    }
    
    @GetMapping("/importar")
    public String importarPage(HttpSession session, Model model) {
        String usuario = (String) session.getAttribute("usuario");
        if (usuario == null || usuario.isEmpty()) {
            return "redirect:/";
        }
        
        model.addAttribute("usuario", usuario);
        return "importar";
    }
    
    @PostMapping("/importar-csv")
    public String importarCSV(@RequestParam("file") MultipartFile file, 
                             HttpSession session, Model model) {
        String usuario = (String) session.getAttribute("usuario");
        if (usuario == null || usuario.isEmpty()) {
            return "redirect:/";
        }
        
        try {
        	inscricaoService.truncate();
            inscricaoService.importarCSV(file);
            model.addAttribute("success", "CSV importado com sucesso!");
        } catch (Exception e) {
            model.addAttribute("error", "Erro ao importar CSV: " + e.getMessage());
        }
        
        model.addAttribute("usuario", usuario);
        return "importar";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("usuario");
        return "redirect:/";
    }
}