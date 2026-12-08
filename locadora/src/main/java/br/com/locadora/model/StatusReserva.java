package br.com.locadora.model;

// RF08 - situação de uma reserva na fila de espera de um livro
public enum StatusReserva {
    ATIVA,          // esperando na fila (ainda sem cópia separada)
    NOTIFICADA,     // chegou a vez: uma cópia foi separada (RESERVADO) e o cliente foi avisado
    ATENDIDA,       // o cliente alugou a cópia separada
    CANCELADA       // o cliente desistiu
}
