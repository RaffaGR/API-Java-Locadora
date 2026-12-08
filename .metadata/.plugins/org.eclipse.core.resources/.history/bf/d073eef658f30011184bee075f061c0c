package br.com.locadora.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

// MODEL (entidade) - RF04 (cadastro de livros) e RF05 (exemplares)
@Entity
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    private String editora;
    private Integer anoPublicacao;
    private String isbn;

    @Column(length = 2000)              // sinopse é texto grande (o padrão seria só 255 letras)
    private String sinopse;

    private String capaUrl;             // capa = link da imagem (não fazemos upload de arquivo)
    private String categoria;           // gênero: Romance, Ficção, Técnico...
    private boolean digital;            // false = livro físico | true = e-book
    private int quantidadeExemplares;   // quantas cópias criar no cadastro

    // COMPOSIÇÃO (todo-parte): o Livro é o "todo" e os Exemplares são as "partes".
    // mappedBy = "livro"   -> quem guarda a ligação é o atributo "livro" da classe Exemplar (coluna livro_id)
    // cascade = ALL        -> o que acontece com o livro (salvar, apagar) acontece com os exemplares
    // orphanRemoval = true -> exemplar tirado da lista é apagado do banco (parte não vive sem o todo)
    // @JsonIgnore          -> a lista não vai no JSON do livro (evita loop infinito livro->exemplar->livro...)
    
    @OneToMany(mappedBy = "livro", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Exemplar> exemplares = new ArrayList<>();

    public Livro() {
    }

    // COMPOSIÇÃO: o Exemplar é criado AQUI DENTRO, com "new", pelo próprio Livro
    // (igual ao Caminhao da revisão, que cria o Motor dentro dele: this.motor = new Motor(...)).
    
    public Exemplar adicionarExemplar() {
        int numero = exemplares.size() + 1;
        String letra = digital ? "D" : "F";                                     // D = digital, F = físico
        Exemplar novo = new Exemplar(this, "L" + id + "-" + letra + numero);    // ex.: L1-F1, L1-F2
        exemplares.add(novo);
        return novo;
    }

    // CÓPIA DEFENSIVA na saída: devolve uma CÓPIA que não pode ser alterada.
    // Se devolvesse a lista original, alguém poderia fazer getExemplares().clear()
    // e, por causa do orphanRemoval, APAGAR os exemplares do banco!
    public List<Exemplar> getExemplares() {
        return List.copyOf(exemplares);
    }

    // ===== Getters e Setters =====

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getEditora() { return editora; }
    public void setEditora(String editora) { this.editora = editora; }

    public Integer getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(Integer anoPublicacao) { this.anoPublicacao = anoPublicacao; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getSinopse() { return sinopse; }
    public void setSinopse(String sinopse) { this.sinopse = sinopse; }

    public String getCapaUrl() { return capaUrl; }
    public void setCapaUrl(String capaUrl) { this.capaUrl = capaUrl; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public boolean isDigital() { return digital; }
    public void setDigital(boolean digital) { this.digital = digital; }

    public int getQuantidadeExemplares() { return quantidadeExemplares; }
    public void setQuantidadeExemplares(int quantidadeExemplares) { this.quantidadeExemplares = quantidadeExemplares; }
}