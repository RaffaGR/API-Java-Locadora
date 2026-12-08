package br.com.locadora.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Notificacao;
import br.com.locadora.model.Usuario;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    // RF12: painel do usuário, da mais nova para a mais antiga
    List<Notificacao> findByUsuarioOrderByIdDesc(Usuario usuario);
}