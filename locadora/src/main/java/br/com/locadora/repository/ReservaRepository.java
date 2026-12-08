package br.com.locadora.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Livro;
import br.com.locadora.model.Reserva;
import br.com.locadora.model.StatusReserva;
import br.com.locadora.model.Usuario;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // RF08: a fila de um livro, na ordem de chegada (menor id = reservou primeiro)
    List<Reserva> findByLivroAndStatusOrderByIdAsc(Livro livro, StatusReserva status);

    // RF08: o usuário já está na fila deste livro? (ATIVA ou NOTIFICADA)
    boolean existsByUsuarioAndLivroAndStatusIn(Usuario usuario, Livro livro, Collection<StatusReserva> status);

    // RF09: há gente esperando este livro? (então não renova)
    boolean existsByLivroAndStatus(Livro livro, StatusReserva status);

    // RF07: o cliente tem uma cópia separada esperando por ele?
    Optional<Reserva> findFirstByUsuarioAndLivroAndStatus(Usuario usuario, Livro livro, StatusReserva status);

    // Minhas reservas, da mais nova para a mais antiga
    List<Reserva> findByUsuarioOrderByIdDesc(Usuario usuario);
}
