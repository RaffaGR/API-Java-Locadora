package br.com.locadora.exception;

// EXCEÇÃO PRÓPRIA: nasce por HERANÇA (extends). Representa "a regra do negócio não permite isso agora".
//
// Estende IllegalStateException de propósito: o TratadorDeErros já traduz IllegalStateException em 409,
// então ela funciona mesmo sem handler novo. O handler específico só acrescenta o CÓDIGO na resposta.
//
// Por que não usar IllegalStateException direto? Porque ela só leva uma mensagem em texto. Quem consome
// a API (o front-end, por exemplo) não deveria ter que ler a frase para decidir o que fazer:
// com o código, basta testar  codigo == "SEM_EXEMPLAR_DISPONIVEL"  e oferecer o botão "Reservar".
public class RegraDeNegocioException extends IllegalStateException {

    // ENUM aninhado: lista FIXA dos motivos possíveis (não dá para inventar um código com erro de digitação)
    public enum Codigo {
        SEM_EXEMPLAR_DISPONIVEL,    // RF07: todos os exemplares estão emprestados
        HA_EXEMPLAR_DISPONIVEL,     // RF08: não precisa reservar, é só alugar
        JA_NA_FILA,                 // RF08: o usuário já tem reserva deste livro
        FORA_DA_FILA,               // RF08: a reserva não está mais esperando (já foi atendida/cancelada)
        RESERVA_PENDENTE,           // RF09: há gente esperando o livro, então não renova
        LIMITE_RENOVACOES,          // RF09: já renovou o máximo permitido
        LOCACAO_EM_ATRASO           // RF09: locação vencida não renova
    }

    // Toda exceção do Java é "Serializable" (pode virar bytes); este número identifica a versão da classe.
    // O Eclipse/STS avisa quando falta.
    private static final long serialVersionUID = 1L;

    private final Codigo codigo;

    public RegraDeNegocioException(Codigo codigo, String mensagem) {
        super(mensagem);            // a mensagem vai para a classe mãe (IllegalStateException)
        this.codigo = codigo;
    }

    public Codigo getCodigo() {
        return codigo;
    }
}
