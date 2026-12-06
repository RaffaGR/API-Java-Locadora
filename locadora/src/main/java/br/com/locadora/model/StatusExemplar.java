package br.com.locadora.model;

// RF05 - situação de cada cópia
public enum StatusExemplar {
    DISPONIVEL,     // na prateleira, pode ser alugado
    ALUGADO,        // está com algum cliente
    RESERVADO       // separado para o primeiro da fila de reserva (RF10)
}