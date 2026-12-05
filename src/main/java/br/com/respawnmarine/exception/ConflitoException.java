package br.com.respawnmarine.exception;

import org.springframework.http.HttpStatus;

/** 409: operação em conflito (por exemplo, duplicada). */
public class ConflitoException extends ApiException {
    public ConflitoException(String mensagem) {
        super(HttpStatus.CONFLICT, mensagem);
    }
}
