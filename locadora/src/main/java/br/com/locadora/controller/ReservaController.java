package br.com.locadora.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.locadora.model.Reserva;
import br.com.locadora.model.Usuario;
import br.com.locadora.service.AutenticacaoService;
import br.com.locadora.service.ReservaService;

// CONTROLLER - RF08
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final AutenticacaoService autenticacaoService;

    public ReservaController(ReservaService reservaService, AutenticacaoService autenticacaoService) {
        this.reservaService = reservaService;
        this.autenticacaoService = autenticacaoService;
    }

    // RF08: entra na fila de um livro com todos os exemplares emprestados     POST /reservas?livroId=1
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva reservar(@RequestHeader("token") String token, @RequestParam("livroId") Long livroId) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return reservaService.reservar(logado, livroId);
    }

    // Minhas reservas     GET /reservas
    @GetMapping
    public List<Reserva> minhasReservas(@RequestHeader("token") String token) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return reservaService.minhasReservas(logado);
    }

    // Minha posição na fila (1 = sou o próximo)     GET /reservas/3/posicao
    @GetMapping("/{id}/posicao")
    public Map<String, Object> posicao(@RequestHeader("token") String token, @PathVariable("id") Long id) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        Map<String, Object> resposta = new HashMap<>();
        resposta.put("reservaId", id);
        resposta.put("posicao", reservaService.posicaoNaFila(id, logado));
        return resposta;
    }

    // Desistir da reserva     PUT /reservas/3/cancelar
    @PutMapping("/{id}/cancelar")
    public Reserva cancelar(@RequestHeader("token") String token, @PathVariable("id") Long id) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return reservaService.cancelar(id, logado);
    }
}
