package br.com.locadora.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

// MODEL (entidade) - RF12: mensagem guardada no "painel" do usuário
@Entity
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore                         // não repete os dados do usuário em cada notificação
    private Usuario usuario;

    @Column(length = 500)
    private String mensagem;

    private LocalDateTime dataHora;

    // Para o Hibernate
    protected Notificacao() {
    }

    public Notificacao(Usuario usuario, String mensagem) {
        this.usuario = usuario;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getDataHora() { return dataHora; }
}