package br.com.locadora.service;

import org.springframework.stereotype.Component;

import br.com.locadora.model.Usuario;
import br.com.locadora.Log;

// Filha 1: sobrescreve o método abstrato E o método virtual (igual NotificacaoEmail da revisão)
// @Component = o Spring cria um objeto desta classe e guarda para injetar onde precisar
@Component
public class NotificadorEmail extends Notificador {

    public NotificadorEmail() {
        super("EMAIL");         // 1ª linha OBRIGATÓRIA: Notificador não tem construtor vazio
    }

    @Override
    public void enviar(Usuario destinatario, String mensagem) {
        // Simulação: e-mail de verdade precisaria de servidor SMTP. Mostramos no console.
        Log.registrar(canal, formatarCabecalho(destinatario) + " | " + mensagem);
    }

    // Sobrescrita do método virtual: o e-mail usa o endereço de e-mail no cabeçalho
    @Override
    public String formatarCabecalho(Usuario destinatario) {
        return "Para: " + destinatario.getEmail();
    }
}