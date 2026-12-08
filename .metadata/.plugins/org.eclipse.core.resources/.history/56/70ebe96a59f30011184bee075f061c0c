package br.com.locadora.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.locadora.model.Exemplar;
import br.com.locadora.model.Livro;
import br.com.locadora.repository.ExemplarRepository;
import br.com.locadora.repository.LivroRepository;

// SERVICE - RF04 (cadastro de livros), RF05 (exemplares) e RF06 (busca)
@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final ExemplarRepository exemplarRepository;

    public LivroService(LivroRepository livroRepository, ExemplarRepository exemplarRepository) {
        this.livroRepository = livroRepository;
        this.exemplarRepository = exemplarRepository;
    }

    // RF04 + RF05: cadastra o livro e cria um Exemplar para cada cópia.
    // @Transactional = tudo ou nada: se der erro no meio, o banco desfaz tudo (rollback).
    @Transactional
    public Livro cadastrar(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }
        if (livro.getQuantidadeExemplares() <= 0) {
            throw new IllegalArgumentException("quantidadeExemplares precisa ser maior que zero");
        }
        if (livro.getIsbn() != null && livroRepository.existsByIsbn(livro.getIsbn())) {
            throw new IllegalArgumentException("Já existe livro com o ISBN " + livro.getIsbn());
        }

        Livro salvo = livroRepository.save(livro);              // 1) salva: o banco gera o id

        for (int i = 1; i <= salvo.getQuantidadeExemplares(); i++) {
            Exemplar exemplar = salvo.adicionarExemplar();        // 2) o LIVRO cria o exemplar (composição)
            exemplarRepository.save(exemplar);                    // 3) grava o exemplar no banco
        }
        return salvo;
    }

    // RF06: busca por título. Sem título = lista todos.
    public List<Livro> buscar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return livroRepository.findAll();
        }
        return livroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Livro " + id + " não encontrado"));
    }

    // RF05: cada cópia do livro com o seu status.
    // @Transactional aqui mantém a conexão aberta enquanto o Hibernate carrega a lista.
    @Transactional
    public List<Exemplar> listarExemplares(Long livroId) {
        Livro livro = buscarPorId(livroId); 
        return livro.getExemplares();
    }
}