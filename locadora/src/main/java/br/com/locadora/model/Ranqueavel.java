package br.com.locadora.model;

import java.util.Comparator;

// INTERFACE - RF13: o CONTRATO de tudo o que pode aparecer em um ranking de locações.
// Interface diz O QUE a classe sabe fazer (métodos sem corpo), nunca COMO, e não guarda estado.
//
// Diferença para a classe abstrata Notificador:
//   - uma classe herda de UMA só classe (extends), mas pode implementar VÁRIAS interfaces (implements)
//   - interface não tem atributos de instância nem construtor
//   - classes que NÃO têm nada a ver (LivroMaisAlugado e UsuarioAtivo) podem cumprir o mesmo contrato
public interface Ranqueavel {

    // Métodos de interface são public e abstract automaticamente
    long totalLocacoes();       // quantas locações o item acumulou

    String rotulo();            // como o item aparece no ranking (título do livro, nome do usuário...)

    // MÉTODO ESTÁTICO de interface (Java 8+): a regra de ordem do ranking mora junto do contrato.
    // Mais locações primeiro; no empate, ordem alfabética do rótulo.
    static Comparator<Ranqueavel> ordemDoRanking() {
        return Comparator.comparingLong(Ranqueavel::totalLocacoes).reversed()
                .thenComparing(Ranqueavel::rotulo);
    }
}
