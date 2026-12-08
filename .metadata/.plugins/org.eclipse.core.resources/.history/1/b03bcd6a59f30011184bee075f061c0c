package br.com.locadora.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Tradutor de ERROS para respostas HTTP.
// @RestControllerAdvice = "vigia" todos os controllers: se qualquer código (service, model...)
// lançar uma exceção com "throw", ela sobe até aqui e vira um JSON {"erro": "mensagem"}.
// Assim o SERVICE não precisa saber nada de HTTP: ele só lança exceções normais do Java.
// (Sem esta classe, toda exceção nossa viraria "500 Internal Server Error".)
@RestControllerAdvice
public class TratadorDeErros {

    // 400 Bad Request: dado inválido ou id que não existe (ex.: "E-mail já cadastrado")
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> dadoInvalido(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 403 Forbidden: token inválido, senha errada ou perfil sem permissão
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> acessoNegado(SecurityException e) {
        return responder(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // 409 Conflict: a operação não combina com a situação atual (ex.: exemplar já alugado)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflito(IllegalStateException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    // Monta a resposta: código HTTP + corpo {"erro": "..."}
    private ResponseEntity<Map<String, String>> responder(HttpStatus status, String mensagem) {
        Map<String, String> corpo = new HashMap<>();
        corpo.put("erro", mensagem);
        return ResponseEntity.status(status).body(corpo);
    }
}