package br.com.locadora.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.locadora.exception.RegraDeNegocioException;
import br.com.locadora.exception.RegraDeNegocioException.Codigo;
import br.com.locadora.model.Exemplar;
import br.com.locadora.model.Livro;
import br.com.locadora.model.Reserva;
import br.com.locadora.model.StatusExemplar;
import br.com.locadora.model.StatusReserva;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.ExemplarRepository;
import br.com.locadora.repository.ReservaRepository;
import br.com.locadora.util.Fila;

// SERVICE - RF08 (fila de reservas). Também fornece o atenderFila(), usado pela devolução (RF10).
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final ExemplarRepository exemplarRepository;
    private final LivroService livroService;
    private final NotificacaoService notificacaoService;

    public ReservaService(ReservaRepository reservaRepository, ExemplarRepository exemplarRepository,
                          LivroService livroService, NotificacaoService notificacaoService) {
        this.reservaRepository = reservaRepository;
        this.exemplarRepository = exemplarRepository;
        this.livroService = livroService;
        this.notificacaoService = notificacaoService;
    }

    // RF08: entra no fim da fila, mas SÓ se todos os exemplares estiverem emprestados
    @Transactional
    public Reserva reservar(Usuario usuario, Long livroId) {
        Livro livro = livroService.buscarPorId(livroId);

        if (exemplarRepository.existsByLivroAndStatus(livro, StatusExemplar.DISPONIVEL)) {
            throw new RegraDeNegocioException(Codigo.HA_EXEMPLAR_DISPONIVEL,
                    "Há exemplar disponível: faça a locação em vez de reservar");
        }
        if (reservaRepository.existsByUsuarioAndLivroAndStatusIn(usuario, livro,
                List.of(StatusReserva.ATIVA, StatusReserva.NOTIFICADA))) {
            throw new RegraDeNegocioException(Codigo.JA_NA_FILA, "Você já está na fila deste livro");
        }
        return reservaRepository.save(new Reserva(usuario, livro));
    }

    // Desistência: só o dono cancela. Se já havia um exemplar separado para ele,
    // a cópia é liberada e repassada para o próximo da fila (ou volta para a prateleira).
    @Transactional
    public Reserva cancelar(Long reservaId, Usuario logado) {
        Reserva reserva = buscarPorId(reservaId);
        if (!reserva.getUsuario().getId().equals(logado.getId())) {
            throw new SecurityException("Só o dono da reserva pode cancelá-la");
        }

        reserva.cancelar();                         // lança exceção se já foi atendida/cancelada
        reservaRepository.save(reserva);

        Exemplar separado = reserva.getExemplar();  // null quando ainda estava ATIVA (sem cópia separada)
        if (separado != null) {
            separado.liberarReserva();              // RESERVADO -> DISPONIVEL
            exemplarRepository.save(separado);
            atenderFila(separado);                  // alguém espera? então separa de novo para o próximo
        }
        return reserva;
    }

    // RF10: um exemplar acabou de ficar DISPONIVEL. Se há fila, separa para o PRIMEIRO e avisa;
    // se não há, a cópia fica na prateleira. (Usado pela devolução e pelo cancelamento.)
    @Transactional
    public void atenderFila(Exemplar exemplar) {
        Livro livro = exemplar.getLivro();
        Optional<Reserva> primeira = filaDoLivro(livro).proxima();   // DEQUEUE: sai quem está na FRENTE
        if (primeira.isEmpty()) {
            return;                                 // ninguém na fila
        }

        Reserva reserva = primeira.get();
        exemplar.separarParaReserva();              // DISPONIVEL -> RESERVADO
        reserva.notificarComExemplar(exemplar);     // ATIVA -> NOTIFICADA (guarda qual cópia)
        exemplarRepository.save(exemplar);
        reservaRepository.save(reserva);

        // RF12: avisa por todos os canais (e-mail e painel) - polimorfismo do NotificacaoService
        notificacaoService.notificar(reserva.getUsuario(),
                "Chegou a sua vez na fila: o livro \"" + livro.getTitulo()
                + "\" foi separado para você. Faça a locação para retirá-lo.");
    }

    // Monta a fila FIFO do livro com as reservas ATIVAS, na ordem de chegada.
    // O BANCO guarda as reservas (a verdade); a Fila é montada na hora de usar. Como quem é atendido muda
    // de ATIVA para NOTIFICADA, na próxima vez a fila já nasce sem ele.
    // (Só para buscar o primeiro, o findFirst...OrderByIdAsc do repository bastaria; a Fila existe
    // para modelar o FIFO e para calcular a posição.)
    public Fila<Reserva> filaDoLivro(Livro livro) {
        Fila<Reserva> fila = new Fila<>();
        for (Reserva reserva : reservaRepository.findByLivroAndStatusOrderByIdAsc(livro, StatusReserva.ATIVA)) {
            fila.entrar(reserva);               // ENQUEUE: entra no FIM, mantendo a ordem de chegada
        }
        return fila;
    }

    // Em que posição da fila a minha reserva está? (1 = sou o próximo)
    public int posicaoNaFila(Long reservaId, Usuario logado) {
        Reserva reserva = buscarPorId(reservaId);
        if (!reserva.getUsuario().getId().equals(logado.getId())) {
            throw new SecurityException("Só o dono da reserva pode ver a posição");
        }
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            throw new RegraDeNegocioException(Codigo.FORA_DA_FILA,
                    "Esta reserva não está mais na fila (status " + reserva.getStatus() + ")");
        }
        return filaDoLivro(reserva.getLivro()).posicaoDe(reserva);
    }

    public List<Reserva> minhasReservas(Usuario usuario) {
        return reservaRepository.findByUsuarioOrderByIdDesc(usuario);
    }

    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reserva " + id + " não encontrada"));
    }
}
