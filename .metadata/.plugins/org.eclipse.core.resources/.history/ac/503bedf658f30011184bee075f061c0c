package br.com.locadora.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.locadora.model.Usuario;

// REPOSITORY = a camada que conversa com o banco.
// JpaRepository<Usuario, Long> é uma INTERFACE GENÉRICA: <T = Usuario, ID = Long>
// (igual ao RepositorioBase<T> da revisão). Só por estender ela, já ganhamos
// save(), findById(), findAll(), count(), deleteById()... sem escrever nada.
// O Spring cria a implementação sozinho ao subir.

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // "Query derivada": o Spring lê o NOME do método e monta o SQL.
    // findByEmail -> select * from usuario where email = ?
    // Optional = "caixa" que pode vir vazia (quando não acha ninguém)
    Optional<Usuario> findByEmail(String email); // usa-se um recurso do Java chamado Reflection para dividir e ir montando a query

    Optional<Usuario> findByToken(String token);

    boolean existsByEmail(String email);
}