package br.com.locadora.model;

import java.time.LocalDate;

// OBJETO IMUTÁVEL - RF10: o comprovante que o operador recebe ao registrar uma devolução.
// Imutável = depois de criado, NUNCA mais muda. As regras estão todas aqui:
//   1) classe "final": ninguém herda e quebra a regra com uma filha mutável
//   2) atributos "private final": recebem valor UMA vez, no construtor
//   3) sem setters: só getters
//   4) atributo mutável (List, Date...) exigiria CÓPIA DEFENSIVA (como o List.copyOf do Livro).
//      Aqui não precisa: Long, String, LocalDate e primitivos já são imutáveis.
// Contraste: a Locacao (entidade) MUDA de estado ao longo da vida; o comprovante é só um "retrato" do momento.
// (Não é entidade: não vai para o banco. É só o objeto que a API devolve.)
// Em Java 16+ tudo isto cabe em uma linha com record: public record ComprovanteDevolucao(Long locacaoId, ...) {}
public final class ComprovanteDevolucao {

    private final Long locacaoId;
    private final String codigoExemplar;
    private final String tituloLivro;
    private final LocalDate dataPrevista;
    private final LocalDate dataDevolucao;
    private final long diasDeAtraso;
    private final double multa;

    public ComprovanteDevolucao(Long locacaoId, String codigoExemplar, String tituloLivro,
                                LocalDate dataPrevista, LocalDate dataDevolucao,
                                long diasDeAtraso, double multa) {
        this.locacaoId = locacaoId;
        this.codigoExemplar = codigoExemplar;
        this.tituloLivro = tituloLivro;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = dataDevolucao;
        this.diasDeAtraso = diasDeAtraso;
        this.multa = multa;
    }

    public Long getLocacaoId() { return locacaoId; }
    public String getCodigoExemplar() { return codigoExemplar; }
    public String getTituloLivro() { return tituloLivro; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public long getDiasDeAtraso() { return diasDeAtraso; }
    public double getMulta() { return multa; }

    @Override
    public String toString() {
        return "ComprovanteDevolucao{locacaoId=" + locacaoId + ", exemplar=" + codigoExemplar
                + ", livro=" + tituloLivro + ", prevista=" + dataPrevista + ", devolucao=" + dataDevolucao
                + ", diasDeAtraso=" + diasDeAtraso + ", multa=" + multa + "}";
    }
}
