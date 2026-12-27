package com.techstore.exception;

/** Lançada quando o e-mail do cadastro já pertence a outro usuário. Vira HTTP 409. */
public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
