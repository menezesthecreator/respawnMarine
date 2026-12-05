package br.com.respawnmarine.exception;

import org.springframework.http.HttpStatus;

/** 403: o usuário não tem permissão para a operação. */
public class AcessoNegadoException extends ApiException {
    public AcessoNegadoException(String mensagem) {
        super(HttpStatus.FORBIDDEN, mensagem);
    }
}
