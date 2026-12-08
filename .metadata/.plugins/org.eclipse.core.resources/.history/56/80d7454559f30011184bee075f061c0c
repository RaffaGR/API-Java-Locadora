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

    public void alugar() {
        if (status == StatusExemplar.ALUGADO) {
            throw new IllegalStateException("O exemplar " + codigo + " já está alugado");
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

    // ===== Só getters (somente leitura por fora) =====

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public StatusExemplar getStatus() { return status; }
    public Livro getLivro() { return livro; }
}