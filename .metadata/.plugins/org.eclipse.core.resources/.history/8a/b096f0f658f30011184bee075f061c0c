package br.com.locadora.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import br.com.locadora.model.Notificacao;
import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.service.AutenticacaoService;
import br.com.locadora.service.NotificacaoService;
import br.com.locadora.service.UsuarioService;

// CONTROLLER - RF12
@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;
    private final AutenticacaoService autenticacaoService;
    private final UsuarioService usuarioService;

    public NotificacaoController(NotificacaoService notificacaoService, AutenticacaoService autenticacaoService,
                                 UsuarioService usuarioService) {
        this.notificacaoService = notificacaoService;
        this.autenticacaoService = autenticacaoService;
        this.usuarioService = usuarioService;
    }

    // RF12: meu painel de avisos     GET /notificacoes
    @GetMapping
    public List<Notificacao> meuPainel(@RequestHeader("token") String token) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return notificacaoService.painelDoUsuario(logado);
    }

    // RF12: ADMIN manda um aviso para alguém     POST /notificacoes/enviar?usuarioId=3&mensagem=Oi
    @PostMapping("/enviar")
    public Map<String, String> enviar(@RequestHeader("token") String token,
                                      @RequestParam("usuarioId") Long usuarioId,
                                      @RequestParam("mensagem") String mensagem) {
        autenticacaoService.exigirPerfil(token, Perfil.ADMIN);
        Usuario destino = usuarioService.buscarPorId(usuarioId);
        notificacaoService.notificar(destino, mensagem);
        Map<String, String> resposta = new HashMap<>();
        resposta.put("mensagem", "Aviso enviado para " + destino.getNome());
        return resposta;
    }
}