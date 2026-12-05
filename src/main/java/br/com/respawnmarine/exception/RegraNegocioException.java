package br.com.respawnmarine.exception;

import org.springframework.http.HttpStatus;

/** 400: dado inválido ou regra de negócio violada. */
public class RegraNegocioException extends ApiException {
    public RegraNegocioException(String mensagem) {
        super(HttpStatus.BAD_REQUEST, mensagem);
    }
}
