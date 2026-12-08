package br.com.locadora.service;

import org.springframework.stereotype.Component;

import br.com.locadora.model.Notificacao;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.NotificacaoRepository;
import br.com.locadora.Log;

// Filha 2: implementa SÓ o abstrato e REUTILIZA o formatarCabecalho() herdado
// (igual NotificacaoSms da revisão)
@Component
public class NotificadorPainel extends Notificador {

    private final NotificacaoRepository notificacaoRepository;

    public NotificadorPainel(NotificacaoRepository notificacaoRepository) {
        super("PAINEL");
        this.notificacaoRepository = notificacaoRepository;
    }

    @Override
    public void enviar(Usuario destinatario, String mensagem) {
        // Painel = guarda no banco. O usuário vê em GET /notificacoes
        notificacaoRepository.save(new Notificacao(destinatario, mensagem));
        Log.registrar(canal, formatarCabecalho(destinatario) + " | salvo no painel");
    }
}