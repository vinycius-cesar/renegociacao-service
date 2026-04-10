package com.itau.renegociacao.exception;

public class ClienteNotFoundException extends RuntimeException {

    public ClienteNotFoundException(String clienteId) {
        super("Nenhuma divida encontrada para o cliente: " + clienteId);
    }
}
