package br.com.locadora.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Livro;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    // RF06: busca por pedaço do título, sem ligar para maiúscula/minúscula
    // -> select * from livro where upper(titulo) like upper('%texto%')
    List<Livro> findByTituloContainingIgnoreCase(String titulo); 

    boolean existsByIsbn(String isbn);
}