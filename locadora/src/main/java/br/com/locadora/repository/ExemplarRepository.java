package br.com.locadora.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Exemplar;
import br.com.locadora.model.Livro;
import br.com.locadora.model.StatusExemplar;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    // RF07: primeira cópia do livro com o status pedido (ex.: DISPONIVEL)
    Optional<Exemplar> findFirstByLivroAndStatus(Livro livro, StatusExemplar status);

    // RF08: existe alguma cópia do livro com esse status? (reserva só se não houver DISPONIVEL)
    boolean existsByLivroAndStatus(Livro livro, StatusExemplar status);
}
