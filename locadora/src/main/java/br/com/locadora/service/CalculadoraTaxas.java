package br.com.locadora.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import br.com.locadora.model.Modalidade;

// RF11 - Cálculo de taxas e multas. TODOS os valores em dinheiro ficam aqui.
@Component
public class CalculadoraTaxas {

    // static final = constante: valor fixo, igual para todo mundo, que nunca muda
    public static final double VALOR_LOCACAO = 5.00;    // modelo comercial: R$ 5 por locação
    public static final double TAXA_ENVIO = 10.00;      // RF07: entrega em casa custa + R$ 10
    public static final double MULTA_POR_DIA = 2.00;    // R$ 2 por dia de atraso

    // Valor da locação = preço fixo (+ taxa se for ENVIO)
    public double calcularValorLocacao(Modalidade modalidade) {
        double valor = VALOR_LOCACAO;
        if (modalidade == Modalidade.ENVIO) {
            valor = valor + TAXA_ENVIO;
        }
        return valor;
    }

    // ===== SOBRECARGA DE MÉTODO (polimorfismo estático): mesmo nome, parâmetros diferentes.
    // O compilador escolhe qual chamar pela lista de parâmetros. =====

    // Versão 1: já sei quantos dias atrasou
    public double calcularMulta(long diasDeAtraso) {
        if (diasDeAtraso <= 0) {
            return 0.0;
        }
        return diasDeAtraso * MULTA_POR_DIA;
    }

    // Versão 2: tenho as datas -> calculo os dias e REUTILIZO a versão 1
    public double calcularMulta(LocalDate dataPrevista, LocalDate dataEntrega) {
        return calcularMulta(diasDeAtraso(dataPrevista, dataEntrega));
    }

    // Quantos dias entre a data prevista e a entrega (nunca negativo)
    public long diasDeAtraso(LocalDate dataPrevista, LocalDate dataEntrega) {
        long dias = ChronoUnit.DAYS.between(dataPrevista, dataEntrega);
        if (dias < 0) {
            return 0;
        }
        return dias;
    }
}