package br.com.locadora.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.locadora.model.ComprovanteDevolucao;
import br.com.locadora.model.Locacao;
import br.com.locadora.model.Modalidade;
import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.service.AutenticacaoService;
import br.com.locadora.service.LocacaoService;

// CONTROLLER - RF07, RF09, RF10
// Aqui só decidimos QUEM pode chamar (perfil) e repassamos para o service.
@RestController
@RequestMapping("/locacoes")
public class LocacaoController {

    private final LocacaoService locacaoService;
    private final AutenticacaoService autenticacaoService;

    public LocacaoController(LocacaoService locacaoService, AutenticacaoService autenticacaoService) {
        this.locacaoService = locacaoService;
        this.autenticacaoService = autenticacaoService;
    }

    // RF07: o próprio usuário aluga pela API     POST /locacoes?livroId=1&modalidade=RETIRADA
    // modalidade: RETIRADA, ENVIO ou DIGITAL (PRESENCIAL é só no balcão, rota abaixo)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Locacao alugar(@RequestHeader("token") String token,
                          @RequestParam("livroId") Long livroId,
                          @RequestParam("modalidade") Modalidade modalidade) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return locacaoService.alugarOnline(logado, livroId, modalidade);
    }

    // RF07: o OPERADOR registra a retirada no balcão     POST /locacoes/presencial?clienteId=3&livroId=1
    @PostMapping("/presencial")
    @ResponseStatus(HttpStatus.CREATED)
    public Locacao retiradaPresencial(@RequestHeader("token") String token,
                                      @RequestParam("clienteId") Long clienteId,
                                      @RequestParam("livroId") Long livroId) {
        autenticacaoService.exigirPerfil(token, Perfil.OPERADOR, Perfil.ADMIN);
        return locacaoService.registrarRetiradaPresencial(clienteId, livroId);
    }

    // RF09: o dono renova o próprio empréstimo     PUT /locacoes/5/renovar
    @PutMapping("/{id}/renovar")
    public Locacao renovar(@RequestHeader("token") String token, @PathVariable("id") Long id) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return locacaoService.renovar(id, logado);
    }

    // RF10: OPERADOR dá baixa na devolução e recebe o comprovante (com multa e dias de atraso)
    //       PUT /locacoes/5/devolver
    @PutMapping("/{id}/devolver")
    public ComprovanteDevolucao devolver(@RequestHeader("token") String token, @PathVariable("id") Long id) {
        autenticacaoService.exigirPerfil(token, Perfil.OPERADOR, Perfil.ADMIN);
        return locacaoService.devolver(id);
    }

    // Meu histórico de locações     GET /locacoes
    @GetMapping
    public List<Locacao> meuHistorico(@RequestHeader("token") String token) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return locacaoService.historico(logado);
    }

    // Empréstimos em aberto (para o balcão)     GET /locacoes/abertas
    @GetMapping("/abertas")
    public List<Locacao> abertas(@RequestHeader("token") String token) {
        autenticacaoService.exigirPerfil(token, Perfil.OPERADOR, Perfil.ADMIN);
        return locacaoService.listarAbertas();
    }
}
