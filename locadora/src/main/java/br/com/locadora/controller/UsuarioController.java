package br.com.locadora.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;   // @RestController, @GetMapping, @RequestBody...

import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.service.AutenticacaoService;
import br.com.locadora.service.UsuarioService;

// CONTROLLER = a PORTA DE ENTRADA da API. Recebe a requisição HTTP, chama o service
// e devolve a resposta. O Spring converte JSON -> objeto (entrada) e objeto -> JSON (saída).
// @RestController = esta classe responde requisições e devolve JSON
// @RequestMapping("/usuarios") = todas as rotas daqui começam com /usuarios
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AutenticacaoService autenticacaoService;

    public UsuarioController(UsuarioService usuarioService, AutenticacaoService autenticacaoService) {
        this.usuarioService = usuarioService;
        this.autenticacaoService = autenticacaoService;
    }

    // RF01: cadastro (público, sem token)     POST /usuarios
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)     // responde 201 Created em vez de 200 OK
    public Usuario cadastrar(@RequestBody Usuario usuario) {    // @RequestBody = JSON do corpo vira um Usuario
        return usuarioService.cadastrar(usuario);
    }

    // RF01: login (público)     POST /usuarios/login   corpo: {"email": "...", "senha": "..."}
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Usuario credenciais) {
        Usuario usuario = autenticacaoService.login(credenciais.getEmail(), credenciais.getSenha());
        Map<String, Object> resposta = new HashMap<>();     // Map = pares chave -> valor (vira JSON)
        resposta.put("token", usuario.getToken());          // copie este token para usar nas outras requisições
        resposta.put("nome", usuario.getNome());
        resposta.put("perfil", usuario.getPerfil());
        return resposta;
    }

    // RF02: ver meus dados     GET /usuarios/me   (header token)
    @GetMapping("/me")
    public Usuario meusDados(@RequestHeader("token") String token) {    // @RequestHeader = valor do header
        return autenticacaoService.usuarioLogado(token);
    }

    // RF02: atualizar meus dados     PUT /usuarios/me
    @PutMapping("/me")
    public Usuario atualizar(@RequestHeader("token") String token, @RequestBody Usuario dados) {
        Usuario logado = autenticacaoService.usuarioLogado(token);
        return usuarioService.atualizar(logado, dados);
    }

    // RF03: só ADMIN lista todos os usuários     GET /usuarios
    @GetMapping
    public List<Usuario> listar(@RequestHeader("token") String token) {
        autenticacaoService.exigirPerfil(token, Perfil.ADMIN);
        return usuarioService.listarTodos();
    }

    // RF03: ADMIN troca o perfil de alguém     PUT /usuarios/4/perfil?perfil=OPERADOR
    @PutMapping("/{id}/perfil")
    public Usuario alterarPerfil(@RequestHeader("token") String token,
                                 @PathVariable("id") Long id,                 // {id} da URL
                                 @RequestParam("perfil") Perfil perfil) {     // ?perfil= da URL
        autenticacaoService.exigirPerfil(token, Perfil.ADMIN);
        return usuarioService.alterarPerfil(id, perfil);
    }
}