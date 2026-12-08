package br.com.locadora.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Locacao;
import br.com.locadora.model.Usuario;

public interface LocacaoRepository extends JpaRepository<Locacao, Long> {

    // Histórico do cliente, da mais nova para a mais antiga
    List<Locacao> findByUsuarioOrderByIdDesc(Usuario usuario);

    // Empréstimos em aberto (dataDevolucao is null)
    List<Locacao> findByDataDevolucaoIsNullOrderByIdDesc();
}
