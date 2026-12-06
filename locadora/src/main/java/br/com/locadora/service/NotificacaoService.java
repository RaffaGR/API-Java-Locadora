package br.com.locadora.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.locadora.model.Notificacao;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.NotificacaoRepository;

// SERVICE - RF12 (notificações)
@Service
public class NotificacaoService {

    // Lista do tipo da CLASSE MÃE (abstração). Quem está dentro de verdade:
    // [NotificadorEmail, NotificadorPainel] -> o Spring injeta TODOS os filhos de Notificador.
    // Na UML: AGREGAÇÃO (a lista vem de fora pelo construtor; os notificadores existem sem este service)
    private final List<Notificador> notificadores;
    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(List<Notificador> notificadores, NotificacaoRepository notificacaoRepository) {
        this.notificadores = notificadores;
        this.notificacaoRepository = notificacaoRepository;
    }

    // Envia a mensagem por TODOS os canais
    public void notificar(Usuario usuario, String mensagem) {
        for (Notificador notificador : notificadores) {
            // POLIMORFISMO DINÂMICO: a variável é do tipo Notificador, mas a JVM executa
            // o enviar() do objeto REAL (NotificadorEmail ou NotificadorPainel). Sem if/switch!
            notificador.enviar(usuario, mensagem);
        }
    }

    // Painel do usuário
    public List<Notificacao> painelDoUsuario(Usuario usuario) {
        return notificacaoRepository.findByUsuarioOrderByIdDesc(usuario);
    }
}