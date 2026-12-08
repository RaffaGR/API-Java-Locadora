package br.com.locadora.util;

import java.util.Optional;

// ESTRUTURA DE DADOS FIFO (First In, First Out): quem entra primeiro, sai primeiro.
// É a fila de reservas (RF08/RF10): o primeiro que reservou é o primeiro a ser atendido.
//
// Classe GENÉRICA (<T>): mesma ideia do RepositorioBase<T> da revisão. Escrita uma vez,
// serve para qualquer tipo (Fila<Reserva>, Fila<String>...).
public class Fila<T> {

    // CLASSE ANINHADA AUTORREFERENCIADA: o campo "proximo" tem o MESMO tipo da própria classe (No<E>).
    // Um nó aponta para outro nó, e assim os elementos formam uma "corrente" (lista encadeada).
    // "static": o nó não precisa enxergar a Fila que o contém. "private": só a Fila usa.
    private static class No<E> {
        private final E valor;
        private No<E> proximo;          // AUTORREFERÊNCIA: No aponta para No (null = é o último)

        private No(E valor) {
            this.valor = valor;
        }
    }

    private No<T> inicio;   // FRENTE da fila: quem sai primeiro
    private No<T> fim;      // FUNDO da fila: onde entra o próximo
    private int tamanho;

    // ENQUEUE: entra no FIM da fila
    public void entrar(T valor) {
        No<T> novo = new No<>(valor);
        if (fim == null) {              // fila vazia: o novo nó é ao mesmo tempo a frente e o fundo
            inicio = novo;
        } else {
            fim.proximo = novo;         // o antigo último passa a apontar para o novo
        }
        fim = novo;
        tamanho++;
    }

    // DEQUEUE: sai quem está na FRENTE (Optional = "caixa" que vem vazia se não há ninguém)
    public Optional<T> proxima() {
        if (inicio == null) {
            return Optional.empty();
        }
        T valor = inicio.valor;
        inicio = inicio.proximo;        // a frente anda para o segundo da fila
        if (inicio == null) {           // era o único: a fila ficou vazia
            fim = null;
        }
        tamanho--;
        return Optional.of(valor);
    }

    // PEEK: olha quem está na frente SEM tirar da fila
    public Optional<T> espiar() {
        if (inicio == null) {
            return Optional.empty();
        }
        return Optional.of(inicio.valor);
    }

    // Posição na fila (1 = frente). Devolve 0 se não está na fila. Compara com equals().
    public int posicaoDe(T valor) {
        int posicao = 1;
        for (No<T> atual = inicio; atual != null; atual = atual.proximo) {   // anda seguindo as autorreferências
            if (atual.valor.equals(valor)) {
                return posicao;
            }
            posicao++;
        }
        return 0;
    }

    public int tamanho() {
        return tamanho;
    }

    // toString(): percorre os nós da frente até o fundo. Ex.: Fila[ana -> bia -> caio]
    // (StringBuilder: monta o texto aos poucos, sem criar uma String nova a cada "+")
    @Override
    public String toString() {
        StringBuilder texto = new StringBuilder("Fila[");
        for (No<T> atual = inicio; atual != null; atual = atual.proximo) {
            texto.append(atual.valor);
            if (atual.proximo != null) {
                texto.append(" -> ");
            }
        }
        return texto.append("]").toString();
    }
}
