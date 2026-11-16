package com.biblioteca.controller;

import com.biblioteca.model.*;
import com.biblioteca.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@Controller
public class SiteController {
    private final UsuarioRepository usuarios;
    private final LivroRepository livros;
    private final ReservaRepository reservas;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public SiteController(UsuarioRepository usuarios, LivroRepository livros, ReservaRepository reservas) {
        this.usuarios = usuarios; this.livros = livros; this.reservas = reservas;
    }

    @GetMapping("/") public String inicio() { return "redirect:/login"; }
    @GetMapping("/login") public String login() { return "login"; }

    @PostMapping("/login")
    public String entrar(@RequestParam String email, @RequestParam String senha,
                         HttpSession session, RedirectAttributes msg) {
        Optional<Usuario> usuario = usuarios.findByEmail(email);
        if (usuario.isPresent() && encoder.matches(senha, usuario.get().getSenha())) {
            session.setAttribute("usuarioId", usuario.get().getId());
            session.setAttribute("usuarioNome", usuario.get().getNome());
            return "redirect:/livros";
        }
        msg.addFlashAttribute("erro", "E-mail ou senha inválidos.");
        return "redirect:/login";
    }

    @GetMapping("/cadastro") public String cadastro() { return "cadastro"; }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome, @RequestParam String email,
                            @RequestParam String senha, RedirectAttributes msg) {
        if (usuarios.existsByEmail(email)) {
            msg.addFlashAttribute("erro", "Este e-mail já está cadastrado.");
            return "redirect:/cadastro";
        }
        Usuario u = new Usuario(); u.setNome(nome); u.setEmail(email);
        u.setSenha(encoder.encode(senha)); usuarios.save(u);
        msg.addFlashAttribute("sucesso", "Conta criada! Agora entre com seu e-mail e senha.");
        return "redirect:/login";
    }

    @GetMapping("/livros")
    public String listar(@RequestParam(required = false) String busca, Model model, HttpSession session) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        model.addAttribute("livros", (busca == null || busca.isBlank()) ? livros.findAll()
            : livros.findByNomeContainingIgnoreCaseOrAutorContainingIgnoreCaseOrTemaContainingIgnoreCase(busca, busca, busca));
        model.addAttribute("busca", busca == null ? "" : busca);
        model.addAttribute("nomeUsuario", session.getAttribute("usuarioNome"));
        return "livros";
    }

    @PostMapping("/reservar/{id}")
    public String reservar(@PathVariable Long id, HttpSession session, RedirectAttributes msg) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        Optional<Livro> encontrado = livros.findById(id);
        if (encontrado.isEmpty() || !encontrado.get().isDisponivel() || reservas.existsByLivroIdAndStatus(id, "ATIVA")) {
            msg.addFlashAttribute("erro", "Este livro não está disponível para reserva.");
            return "redirect:/livros";
        }
        Usuario usuario = usuarios.findById((Long) session.getAttribute("usuarioId")).orElseThrow();
        Livro livro = encontrado.get(); livro.setDisponivel(false); livros.save(livro);
        Reserva reserva = new Reserva(); reserva.setUsuario(usuario); reserva.setLivro(livro); reservas.save(reserva);
        msg.addFlashAttribute("sucesso", "Livro reservado com sucesso!");
        return "redirect:/minhas-reservas";
    }

    @GetMapping("/minhas-reservas")
    public String minhasReservas(HttpSession session, Model model) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        model.addAttribute("reservas", reservas.findByUsuarioIdOrderByDataReservaDesc((Long) session.getAttribute("usuarioId")));
        return "reservas";
    }

    @PostMapping("/sair")
    public String sair(HttpSession session) { session.invalidate(); return "redirect:/login"; }
}
