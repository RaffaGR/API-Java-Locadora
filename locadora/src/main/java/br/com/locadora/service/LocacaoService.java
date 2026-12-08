package br.com.locadora.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.locadora.Log;
import br.com.locadora.exception.RegraDeNegocioException;
import br.com.locadora.exception.RegraDeNegocioException.Codigo;
import br.com.locadora.model.ComprovanteDevolucao;
import br.com.locadora.model.Exemplar;
import br.com.locadora.model.Livro;
import br.com.locadora.model.Locacao;
import br.com.locadora.model.Modalidade;
import br.com.locadora.model.Reserva;
import br.com.locadora.model.StatusExemplar;
import br.com.locadora.model.StatusReserva;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.ExemplarRepository;
import br.com.locadora.repository.LocacaoRepository;
import br.com.locadora.repository.ReservaRepository;

// SERVICE - RF07 (locação), RF09 (renovação) e RF10 (devolução)
// Quem pode chamar cada operação (perfil) é decidido no CONTROLLER, com autenticacaoService.exigirPerfil().
@Service
public class LocacaoService {

    // Regras de PRAZO ficam aqui (a CalculadoraTaxas guarda só o que é dinheiro)
    public static final int PRAZO_DIAS = 7;             // prazo inicial da locação
    public static final int DIAS_POR_RENOVACAO = 7;     // quanto cada renovação estende
    public static final int MAX_RENOVACOES = 2;         // limite de renovações por locação

    private final LocacaoRepository locacaoRepository;
    private final ExemplarRepository exemplarRepository;
    private final ReservaRepository reservaRepository;
    private final LivroService livroService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final CalculadoraTaxas calculadora;

    public LocacaoService(LocacaoRepository locacaoRepository, ExemplarRepository exemplarRepository,
                          ReservaRepository reservaRepository, LivroService livroService,
                          UsuarioService usuarioService, ReservaService reservaService,
                          CalculadoraTaxas calculadora) {
        this.locacaoRepository = locacaoRepository;
        this.exemplarRepository = exemplarRepository;
        this.reservaRepository = reservaRepository;
        this.livroService = livroService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
        this.calculadora = calculadora;
    }

    // ===================== RF07 =====================

    // RF07 (online): o PRÓPRIO cliente aluga pela API. Modalidades: RETIRADA, ENVIO ou DIGITAL.
    @Transactional
    public Locacao alugarOnline(Usuario cliente, Long livroId, Modalidade modalidade) {
        if (modalidade == null) {
            throw new IllegalArgumentException("Modalidade é obrigatória");
        }
        if (modalidade == Modalidade.PRESENCIAL) {
            throw new IllegalArgumentException("A modalidade PRESENCIAL é registrada pelo operador no balcão");
        }
        if (modalidade == Modalidade.ENVIO
                && (cliente.getEndereco() == null || cliente.getEndereco().isBlank())) {
            throw new IllegalArgumentException("Cadastre um endereço em PUT /usuarios/me para alugar com ENVIO");
        }

        Livro livro = livroService.buscarPorId(livroId);
        validarModalidade(livro, modalidade);
        return criarLocacao(cliente, livro, modalidade);
    }

    // RF07 (balcão): o OPERADOR registra a retirada de um cliente que está na loja
    @Transactional
    public Locacao registrarRetiradaPresencial(Long clienteId, Long livroId) {
        Usuario cliente = usuarioService.buscarPorId(clienteId);
        Livro livro = livroService.buscarPorId(livroId);
        validarModalidade(livro, Modalidade.PRESENCIAL);
        return criarLocacao(cliente, livro, Modalidade.PRESENCIAL);
    }

    // Livro digital só como DIGITAL; livro físico nunca como DIGITAL
    private void validarModalidade(Livro livro, Modalidade modalidade) {
        if (livro.isDigital() && modalidade != Modalidade.DIGITAL) {
            throw new IllegalArgumentException("Livro digital só pode ser locado na modalidade DIGITAL");
        }
        if (!livro.isDigital() && modalidade == Modalidade.DIGITAL) {
            throw new IllegalArgumentException("Livro físico não pode ser locado na modalidade DIGITAL");
        }
    }

    // Parte comum das duas formas de locar: escolhe o exemplar, calcula o valor e grava
    private Locacao criarLocacao(Usuario cliente, Livro livro, Modalidade modalidade) {
        Exemplar exemplar = obterExemplar(cliente, livro);
        double valor = calculadora.calcularValorLocacao(modalidade);
        Locacao locacao = new Locacao(cliente, exemplar, modalidade, valor, PRAZO_DIAS);
        locacaoRepository.save(locacao);
        Log.registrar("LOCACAO", locacao.toString());       // println/log usa o toString() da Locacao
        return locacao;
    }

    // Qual cópia o cliente vai levar?
    private Exemplar obterExemplar(Usuario cliente, Livro livro) {
        // 1) Ele estava na fila e já tem uma cópia SEPARADA? Usa essa (e fecha a reserva).
        Optional<Reserva> reserva = reservaRepository
                .findFirstByUsuarioAndLivroAndStatus(cliente, livro, StatusReserva.NOTIFICADA);
        if (reserva.isPresent()) {
            Exemplar separado = reserva.get().getExemplar();
            separado.retirarReservado();                    // RESERVADO -> ALUGADO
            reserva.get().atender();                        // NOTIFICADA -> ATENDIDA
            exemplarRepository.save(separado);
            reservaRepository.save(reserva.get());
            return separado;
        }

        // 2) Senão, pega a primeira cópia DISPONIVEL (as RESERVADAS não entram: são de quem está na fila)
        Exemplar exemplar = exemplarRepository.findFirstByLivroAndStatus(livro, StatusExemplar.DISPONIVEL)
                .orElseThrow(() -> new RegraDeNegocioException(Codigo.SEM_EXEMPLAR_DISPONIVEL,
                        "Todos os exemplares estão emprestados. Entre na fila: POST /reservas?livroId=" + livro.getId()));
        exemplar.alugar();                                  // DISPONIVEL -> ALUGADO
        return exemplarRepository.save(exemplar);
    }

    // ===================== RF09 =====================

    // RF09: o cliente estende o prazo, desde que ninguém esteja esperando pelo livro
    @Transactional
    public Locacao renovar(Long locacaoId, Usuario logado) {
        Locacao locacao = buscarPorId(locacaoId);

        if (!locacao.getUsuario().getId().equals(logado.getId())) {
            throw new SecurityException("Só o dono da locação pode renová-la");
        }
        if (!locacao.isAberta()) {
            throw new IllegalStateException("Esta locação já foi devolvida");
        }
        if (locacao.isAtrasada()) {
            throw new RegraDeNegocioException(Codigo.LOCACAO_EM_ATRASO,
                    "Locação em atraso não pode ser renovada: devolva o livro");
        }
        if (locacao.getRenovacoes() >= MAX_RENOVACOES) {
            throw new RegraDeNegocioException(Codigo.LIMITE_RENOVACOES,
                    "Limite de " + MAX_RENOVACOES + " renovações atingido");
        }
        Livro livro = locacao.getExemplar().getLivro();
        if (reservaRepository.existsByLivroAndStatus(livro, StatusReserva.ATIVA)) {
            throw new RegraDeNegocioException(Codigo.RESERVA_PENDENTE,
                    "Há reservas pendentes para este livro: não é possível renovar");
        }

        locacao.renovar(DIAS_POR_RENOVACAO);
        return locacaoRepository.save(locacao);
    }

    // ===================== RF10 =====================

    // RF10: dá baixa no empréstimo, calcula a multa, devolve o exemplar ao estoque
    // e já separa a cópia para o primeiro da fila de reservas (se houver).
    // @Transactional = tudo ou nada: se qualquer passo falhar, nada fica gravado pela metade.
    @Transactional
    public ComprovanteDevolucao devolver(Long locacaoId) {
        Locacao locacao = buscarPorId(locacaoId);

        LocalDate hoje = LocalDate.now();
        double multa = calculadora.calcularMulta(locacao.getDataPrevista(), hoje);   // sobrecarga de método
        long diasDeAtraso = calculadora.diasDeAtraso(locacao.getDataPrevista(), hoje);
        locacao.registrarDevolucao(hoje, multa);            // lança exceção se já tinha sido devolvida

        Exemplar exemplar = locacao.getExemplar();
        exemplar.devolver();                                // ALUGADO -> DISPONIVEL
        exemplarRepository.save(exemplar);
        locacaoRepository.save(locacao);

        reservaService.atenderFila(exemplar);               // DISPONIVEL -> RESERVADO, se alguém espera

        Log.registrar("DEVOLUCAO", locacao.toString());

        // O comprovante é um objeto IMUTÁVEL: um "retrato" da devolução, que ninguém altera depois
        return new ComprovanteDevolucao(locacao.getId(), exemplar.getCodigo(), exemplar.getLivro().getTitulo(),
                locacao.getDataPrevista(), hoje, diasDeAtraso, multa);
    }

    // ===================== Consultas =====================

    public Locacao buscarPorId(Long id) {
        return locacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Locação " + id + " não encontrada"));
    }

    // Histórico do próprio cliente
    public List<Locacao> historico(Usuario usuario) {
        return locacaoRepository.findByUsuarioOrderByIdDesc(usuario);
    }

    // Empréstimos em aberto (operador/admin)
    public List<Locacao> listarAbertas() {
        return locacaoRepository.findByDataDevolucaoIsNullOrderByIdDesc();
    }
}
