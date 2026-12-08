package br.com.locadora.model;

import jakarta.persistence.*;

// MODEL (entidade) - RF05: cada cópia identificada individualmente
@Entity
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;              // identificação da cópia. Ex.: "L1-F2" = livro 1, físico nº 2

    @Enumerated(EnumType.STRING)
    private StatusExemplar status;

    @ManyToOne                          // muitos exemplares -> 1 livro (cria a coluna livro_id)
    private Livro livro;

    // Para o Hibernate (protected: ninguém de fora cria um Exemplar "vazio")
    protected Exemplar() {
    }

    // SEM "public": só classes do pacote model (o Livro) conseguem criar um Exemplar.
    // Isso garante a COMPOSIÇÃO: o exemplar só nasce por livro.adicionarExemplar().

    Exemplar(Livro livro, String codigo) {
        this.livro = livro;
        this.codigo = codigo;
        this.status = StatusExemplar.DISPONIVEL;   // todo exemplar nasce disponível (estado inicial seguro)
    }

    // ===== ENCAPSULAMENTO: NÃO existe setStatus(). O status só muda por estes métodos,
    // que conferem a regra ANTES de mudar (igual sacar/depositar da ContaBancaria da revisão). =====
    //
    //   DISPONIVEL --alugar()--------------> ALUGADO --devolver()--> DISPONIVEL
    //   DISPONIVEL --separarParaReserva()--> RESERVADO
    //   RESERVADO  --retirarReservado()----> ALUGADO       (o dono da reserva alugou)
    //   RESERVADO  --liberarReserva()------> DISPONIVEL    (a reserva foi cancelada)

    // RF07: aluguel comum. ALTERADO: antes só barrava ALUGADO, então um exemplar RESERVADO
    // podia ser alugado por qualquer um e "furava" a fila. Agora só sai de DISPONIVEL.
    public void alugar() {
        if (status != StatusExemplar.DISPONIVEL) {
            throw new IllegalStateException("O exemplar " + codigo + " não está disponível para alugar");
        }
        status = StatusExemplar.ALUGADO;
    }

    public void devolver() {
        if (status != StatusExemplar.ALUGADO) {
            throw new IllegalStateException("O exemplar " + codigo + " não está alugado");
        }
        status = StatusExemplar.DISPONIVEL;
    }

    public void separarParaReserva() {
        if (status != StatusExemplar.DISPONIVEL) {
            throw new IllegalStateException("O exemplar " + codigo + " não está disponível para separar");
        }
        status = StatusExemplar.RESERVADO;
    }

    // NOVO (RF07 + RF08): o cliente que estava na fila vem alugar a cópia que foi separada para ele
    public void retirarReservado() {
        if (status != StatusExemplar.RESERVADO) {
            throw new IllegalStateException("O exemplar " + codigo + " não está reservado");
        }
        status = StatusExemplar.ALUGADO;
    }

    // NOVO (RF08): a reserva foi cancelada, a cópia separada volta para a prateleira
    public void liberarReserva() {
        if (status != StatusExemplar.RESERVADO) {
            throw new IllegalStateException("O exemplar " + codigo + " não está reservado");
        }
        status = StatusExemplar.DISPONIVEL;
    }

    // toString(): SOBRESCRITA do método herdado de Object. É o texto usado ao imprimir o objeto
    // (console, log, debug). Sem ele o Java mostra só "Exemplar@3f2a1b" (nome da classe + hash).
    // Mostramos o id do livro (e não o Livro inteiro) para o texto ficar curto.
    @Override
    public String toString() {
        return "Exemplar{id=" + id + ", codigo=" + codigo + ", status=" + status
                + ", livroId=" + (livro == null ? null : livro.getId()) + "}";
    }

    // ===== Só getters (somente leitura por fora) =====

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public StatusExemplar getStatus() { return status; }
    public Livro getLivro() { return livro; }
}
