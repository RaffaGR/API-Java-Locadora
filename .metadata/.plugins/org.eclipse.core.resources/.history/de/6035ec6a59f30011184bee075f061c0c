package br.com.locadora.service;

import br.com.locadora.model.Usuario;

// CLASSE ABSTRATA - RF12 (notificações por e-mail ou painel)
// Define O QUE todo notificador faz (enviar), mas não COMO. Não dá para fazer "new Notificador()".
// Mesma ideia da classe Notificacao da revisão (com NotificacaoEmail e NotificacaoSms).
public abstract class Notificador {

    protected String canal;     // protected ('#' na UML): as classes filhas enxergam

    // Construtor COM parâmetro: por isso as filhas são OBRIGADAS a chamar super("...")
    public Notificador(String canal) {
        this.canal = canal;
    }

    // Método ABSTRATO (sem corpo): obriga cada filha a implementar o "como enviar"
    public abstract void enviar(Usuario destinatario, String mensagem);

    // Método "VIRTUAL" (concreto): já tem um comportamento padrão, mas a filha PODE sobrescrever
    public String formatarCabecalho(Usuario destinatario) {
        return "Para: " + destinatario.getNome();
    }
}