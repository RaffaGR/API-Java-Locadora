package br.com.locadora.model;

// RF03 - Controle de permissões por PERFIL.
// enum = lista FIXA de valores possíveis (não dá para inventar outro perfil).
public enum Perfil {
    ADMIN,      // gerente: cadastra livros, vê relatórios, muda perfis
    OPERADOR,   // balcão: registra retirada presencial e devolução
    CLIENTE     // usuário comum: aluga, reserva, renova e vê o próprio histórico
}