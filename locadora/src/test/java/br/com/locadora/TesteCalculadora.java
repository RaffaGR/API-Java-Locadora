package br.com.locadora;

import java.time.LocalDate;

import br.com.locadora.model.Modalidade;
import br.com.locadora.service.CalculadoraTaxas;

// TESTE RÁPIDO (opcional) do calcularMulta.
// Rode: botão direito no arquivo > Run As > Java Application
public class TesteCalculadora {

    public static void main(String[] args) {
        CalculadoraTaxas calc = new CalculadoraTaxas();   // sem Spring: aqui é só uma classe Java comum

        // O COMPILADOR escolhe qual versão chamar pela LISTA DE PARÂMETROS:
        System.out.println(calc.calcularMulta(3));        // versão (long): o 3 é int e vira long -> 6.0
        System.out.println(calc.calcularMulta(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5)));   // versão (datas): 4 dias -> 8.0
        System.out.println(calc.calcularMulta(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 1)));   // devolveu antes do prazo -> 0.0
        System.out.println(calc.calcularValorLocacao(Modalidade.ENVIO));   // 5 + 10 de envio -> 15.0
    }
}