package br.com.respawnmarine.exception;

import org.springframework.http.HttpStatus;

/**
 * Classe abstrata de todos os erros de negócio da API. Cada subclasse fixa o seu código HTTP
 * (400, 403, 404, 409), e o ApiExceptionHandler converte em resposta JSON.
 */
public abstract class ApiException extends RuntimeException {
    private final HttpStatus status;

    protected ApiException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }

    public static ApiException regra(String m)         { return new RegraNegocioException(m); }
    public static ApiException proibido(String m)      { return new AcessoNegadoException(m); }
    public static ApiException naoEncontrado(String m) { return new NaoEncontradoException(m); }
    public static ApiException conflito(String m)      { return new ConflitoException(m); }
}
