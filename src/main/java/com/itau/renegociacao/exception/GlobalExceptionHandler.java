package com.itau.renegociacao.exception;

import com.itau.renegociacao.api.model.ErroResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClienteNotFoundException.class)
    public ResponseEntity<ErroResponse> handleClienteNotFound(ClienteNotFoundException ex) {
        log.warn("Cliente nao encontrado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse()
                        .codigo("CLIENTE_NAO_ENCONTRADO")
                        .mensagem(ex.getMessage())
                        .timestamp(OffsetDateTime.now()));
    }

    @ExceptionHandler(DividaNotFoundException.class)
    public ResponseEntity<ErroResponse> handleDividaNotFound(DividaNotFoundException ex) {
        log.warn("Divida nao encontrada: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse()
                        .codigo("DIVIDA_NAO_ENCONTRADA")
                        .mensagem(ex.getMessage())
                        .timestamp(OffsetDateTime.now()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Requisicao invalida: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroResponse()
                        .codigo("REQUISICAO_INVALIDA")
                        .mensagem(ex.getMessage())
                        .timestamp(OffsetDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGeneral(Exception ex) {
        log.error("Erro inesperado: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse()
                        .codigo("ERRO_INTERNO")
                        .mensagem("Ocorreu um erro interno. Tente novamente.")
                        .timestamp(OffsetDateTime.now()));
    }
}
