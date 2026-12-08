package br.com.locadora.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

// MODEL (entidade) - RF07, RF09, RF10: o empréstimo de UM exemplar para UM usuário.
// ASSOCIAÇÃO (não composição): a Locacao usa o Usuario e o Exemplar, mas eles existem sem ela.
@Entity
public class Locacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore                         // igual à Notificacao: não repete os dados do usuário
    private Usuario usuario;

    @ManyToOne
    private Exemplar exemplar;

    @Enumerated(EnumType.STRING)
    private Modalidade modalidade;

    private LocalDate dataLocacao;
    private LocalDate dataPrevista;     // até quando o cliente pode ficar com o livro (muda na renovação)
    private LocalDate dataDevolucao;    // null = empréstimo ainda em aberto
    private int renovacoes;             // quantas vezes já foi renovada
    private double valor;               // quanto custou alugar (CalculadoraTaxas)
    private double multa;               // multa por atraso, calculada na devolução

    // Para o Hibernate
    protected Locacao() {
    }

    public Locacao(Usuario usuario, Exemplar exemplar, Modalidade modalidade, double valor, int prazoDias) {
        this.usuario = usuario;
        this.exemplar = exemplar;
        this.modalidade = modalidade;
        this.valor = valor;
        this.dataLocacao = LocalDate.now();
        this.dataPrevista = dataLocacao.plusDays(prazoDias);
    }

    // ===== ENCAPSULAMENTO: sem setters. O estado muda só por estes métodos, que conferem a regra antes. =====

    // RF09: estende o prazo
    public void renovar(int dias) {
        if (!isAberta()) {
            throw new IllegalStateException("Esta locação já foi devolvida");
        }
        // LocalDate é IMUTÁVEL: plusDays() não altera a data, devolve uma NOVA (por isso a atribuição)
        this.dataPrevista = dataPrevista.plusDays(dias);
        this.renovacoes++;
    }

    // RF10: dá baixa no empréstimo. A multa já chega calculada (regra de dinheiro é da CalculadoraTaxas)
    public void registrarDevolucao(LocalDate data, double multa) {
        if (!isAberta()) {
            throw new IllegalStateException("Esta locação já foi devolvida");
        }
        this.dataDevolucao = data;
        this.multa = multa;
    }

    public boolean isAberta() {
        return dataDevolucao == null;
    }

    // A regra do atraso fica na própria Locacao (ela conhece as suas datas). Aparece no JSON como "atrasada".
    // LocalDate.isBefore(): compara datas sem se preocupar com hora
    public boolean isAtrasada() {
        return isAberta() && dataPrevista.isBefore(LocalDate.now());
    }

    // toString(): usado nos logs do LocacaoService. Só o id do usuário (e não o Usuario inteiro):
    // assim e-mail, telefone e endereço nunca vazam para o log.
    @Override
    public String toString() {
        return "Locacao{id=" + id
                + ", usuarioId=" + (usuario == null ? null : usuario.getId())
                + ", exemplar=" + (exemplar == null ? null : exemplar.getCodigo())
                + ", modalidade=" + modalidade
                + ", prevista=" + dataPrevista
                + ", devolucao=" + dataDevolucao
                + ", renovacoes=" + renovacoes
                + ", valor=" + valor + ", multa=" + multa + "}";
    }

    // ===== Só getters =====

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Exemplar getExemplar() { return exemplar; }
    public Modalidade getModalidade() { return modalidade; }
    public LocalDate getDataLocacao() { return dataLocacao; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public int getRenovacoes() { return renovacoes; }
    public double getValor() { return valor; }
    public double getMulta() { return multa; }

    // Como o usuário é @JsonIgnore, expomos só o id e o nome dele no JSON
    public Long getUsuarioId() { return usuario.getId(); }
    public String getUsuarioNome() { return usuario.getNome(); }
}
