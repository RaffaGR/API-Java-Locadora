package br.com.locadora.model;

import java.time.LocalDate;
import java.util.List;

// RF13 - Os "formulários" de cada relatório gerencial.
// Cada relatório é um RECORD (Java 16+): uma classe IMUTÁVEL só de dados. O Java gera sozinho o construtor,
// os getters (sem o "get": titulo(), totalLocacoes()...), equals, hashCode e toString.
// É a versão curta do que fizemos à mão no ComprovanteDevolucao (final + private final + sem setters).
// Não são entidades: não vão para o banco, são só o que a API devolve em JSON.
//
// A classe Relatorios é só um "pacote" para agrupar os records: ninguém cria objeto dela (construtor private).
public final class Relatorios {

    private Relatorios() {
    }

    // Livros mais alugados: quantas vezes cada livro foi locado.
    // "implements Ranqueavel": cumpre o contrato. totalLocacoes() o record já gera sozinho (é um componente);
    // falta só o rotulo().
    public record LivroMaisAlugado(Long livroId, String titulo, String autor, long totalLocacoes)
            implements Ranqueavel {

        @Override
        public String rotulo() {
            return titulo;
        }
    }

    // Usuários ativos: quem mais alugou no período (também é Ranqueavel, mas com um rótulo diferente)
    public record UsuarioAtivo(Long usuarioId, String nome, long totalLocacoes, LocalDate ultimaLocacao)
            implements Ranqueavel {

        @Override
        public String rotulo() {
            return nome;
        }
    }

    // Inadimplência: uma locação em aberto e vencida, com a multa acumulada até hoje
    public record ItemInadimplencia(Long locacaoId, Long usuarioId, String usuarioNome, String tituloLivro,
                                    String codigoExemplar, LocalDate dataPrevista,
                                    long diasDeAtraso, double multaAcumulada) {
    }

    public record RelatorioInadimplencia(List<ItemInadimplencia> itens, long totalUsuarios, double totalMultas) {

        // CONSTRUTOR COMPACTO do record: roda antes de gravar os campos.
        // List.copyOf = CÓPIA DEFENSIVA imutável (mesma ideia do Livro.getExemplares()):
        // quem criou o relatório não consegue alterar a lista depois.
        public RelatorioInadimplencia {
            itens = List.copyOf(itens);
        }
    }

    // Movimentação do acervo: retrato do estoque agora + o que aconteceu nos últimos N dias
    public record MovimentacaoAcervo(int periodoDias, LocalDate desde,
                                     long totalExemplares, long disponiveis, long alugados, long reservados,
                                     long locacoesNoPeriodo, long devolucoesNoPeriodo, long reservasNoPeriodo) {
    }
}
