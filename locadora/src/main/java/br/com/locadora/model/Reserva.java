package br.com.locadora.model;

import java.time.LocalDateTime;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

// MODEL (entidade) - RF08: um lugar na fila de espera de um LIVRO.
// A reserva aponta para o Livro (e não para um Exemplar): a fila é da OBRA,
// qualquer cópia que for devolvida serve para quem está na frente.
@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore                         // igual à Notificacao: não repete os dados do usuário
    private Usuario usuario;

    @ManyToOne
    private Livro livro;

    // Só é preenchido quando chega a vez do cliente (status NOTIFICADA):
    // é a cópia que ficou SEPARADA (RESERVADO) esperando por ele.
    @ManyToOne
    @JsonIgnore
    private Exemplar exemplar;

    // A posição na fila é a ordem do id (quem reservou primeiro tem o menor id).
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    private StatusReserva status;

    // Para o Hibernate
    protected Reserva() {
    }

    // Toda reserva nasce ATIVA, no fim da fila
    public Reserva(Usuario usuario, Livro livro) {
        this.usuario = usuario;
        this.livro = livro;
        this.dataHora = LocalDateTime.now();
        this.status = StatusReserva.ATIVA;
    }

    // ===== ENCAPSULAMENTO: sem setStatus(). O status só muda por estes métodos. =====

    // Chegou a vez: a reserva guarda QUAL exemplar foi separado para o cliente
    public void notificarComExemplar(Exemplar exemplar) {
        if (status != StatusReserva.ATIVA) {
            throw new IllegalStateException("Só uma reserva ATIVA pode receber um exemplar");
        }
        this.exemplar = exemplar;
        this.status = StatusReserva.NOTIFICADA;
    }

    // O cliente alugou o exemplar separado
    public void atender() {
        if (status != StatusReserva.NOTIFICADA) {
            throw new IllegalStateException("Só uma reserva NOTIFICADA pode ser atendida");
        }
        this.status = StatusReserva.ATENDIDA;
    }

    public void cancelar() {
        if (status != StatusReserva.ATIVA && status != StatusReserva.NOTIFICADA) {
            throw new IllegalStateException("A reserva " + id + " não pode ser cancelada (status " + status + ")");
        }
        this.status = StatusReserva.CANCELADA;
    }

    // ===== Só getters =====

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Livro getLivro() { return livro; }
    public Exemplar getExemplar() { return exemplar; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusReserva getStatus() { return status; }

    // ===== equals/hashCode: SOBRESCRITA dos métodos herdados de Object =====
    // Sem isto, equals() compara o ENDEREÇO do objeto na memória. Aqui duas Reservas são "a mesma"
    // se têm o mesmo id. A Fila.posicaoDe() usa equals(). (O id só existe depois de salvar no banco.)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Reserva)) {
            return false;
        }
        Reserva outra = (Reserva) obj;
        return id != null && id.equals(outra.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // toString(): mostra só ids (usuário, livro e a cópia separada), nunca os objetos inteiros
    @Override
    public String toString() {
        return "Reserva{id=" + id
                + ", usuarioId=" + (usuario == null ? null : usuario.getId())
                + ", livroId=" + (livro == null ? null : livro.getId())
                + ", exemplar=" + (exemplar == null ? null : exemplar.getCodigo())
                + ", status=" + status + "}";
    }

    // Como o usuário é @JsonIgnore, expomos só o id dele no JSON ("usuarioId")
    public Long getUsuarioId() { return usuario.getId(); }
}
