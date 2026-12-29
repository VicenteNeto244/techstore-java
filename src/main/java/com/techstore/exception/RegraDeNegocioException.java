package com.techstore.exception;

/** Lançada quando o pedido é válido no formato, mas viola uma regra do negócio. Vira HTTP 400. */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
