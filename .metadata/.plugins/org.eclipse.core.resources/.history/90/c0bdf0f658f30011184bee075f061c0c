package br.com.locadora.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.locadora.model.Exemplar;
import br.com.locadora.model.Livro;
import br.com.locadora.model.Perfil;
import br.com.locadora.service.AutenticacaoService;
import br.com.locadora.service.LivroService;

// CONTROLLER - RF04, RF05, RF06
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;
    private final AutenticacaoService autenticacaoService;

    public LivroController(LivroService livroService, AutenticacaoService autenticacaoService) {
        this.livroService = livroService;
        this.autenticacaoService = autenticacaoService;
    }

    // RF04: só ADMIN cadastra     POST /livros
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(@RequestHeader("token") String token, @RequestBody Livro livro) {
        autenticacaoService.exigirPerfil(token, Perfil.ADMIN);
        return livroService.cadastrar(livro);
    }

    // RF06: público     GET /livros   ou   GET /livros?titulo=casmurro
    @GetMapping
    public List<Livro> buscar(@RequestParam(value = "titulo", required = false) String titulo) {
        return livroService.buscar(titulo);
    }

    // GET /livros/1
    @GetMapping("/{id}")
    public Livro buscarPorId(@PathVariable("id") Long id) {
        return livroService.buscarPorId(id);
    }

    // RF05: cada cópia e seu status     GET /livros/1/exemplares
    @GetMapping("/{id}/exemplares")
    public List<Exemplar> exemplares(@PathVariable("id") Long id) {
        return livroService.listarExemplares(id);
    }
}