package br.com.locadora.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;   // anotações do JPA: @Entity, @Id, @Column...

// MODEL (entidade) - RF01, RF02, RF03
// @Entity = esta classe vira a TABELA "usuario" no banco. Cada objeto = uma LINHA.

@Entity
public class Usuario {

    @Id                                                   // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // o banco gera 1, 2, 3...
    private Long id;

    private String nome;

    @Column(unique = true)          // o banco não aceita dois usuários com o mesmo e-mail
    private String email;

    
    // A senha pode CHEGAR pelo JSON (cadastro/login), mas NUNCA SAI nas respostas
    
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    private String telefone;
    private String endereco;        // obrigatório só para locação por ENVIO

    @Enumerated(EnumType.STRING)    // grava o texto "ADMIN"/"CLIENTE" no banco (e não 0, 1, 2)
    private Perfil perfil;

    @JsonIgnore                     // o token nunca entra nem sai pelo JSON do usuário
    private String token;

    // Construtor vazio: o Hibernate (ao ler do banco) e o Jackson (ao ler o JSON) precisam dele
    public Usuario() {
    }

    // Construtor completo: usado por nós no código (classe DadosIniciais).
    // Ter os dois construtores = SOBRECARGA DE CONSTRUTORES (mesmo nome, parâmetros diferentes)
    public Usuario(String nome, String email, String senha, Perfil perfil) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfil = perfil;
    }

    // ===== ENCAPSULAMENTO: atributos private + getters/setters public =====
    // (no STS: botão direito > Source > Generate Getters and Setters)

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}