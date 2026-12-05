package br.com.respawnmarine.exception;

import org.springframework.http.HttpStatus;

/** 404: recurso inexistente. */
public class NaoEncontradoException extends ApiException {
    public NaoEncontradoException(String mensagem) {
        super(HttpStatus.NOT_FOUND, mensagem);
    }
}
