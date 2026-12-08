package com.biblioteca.util;

/** Violação de uma regra de negócio (RN01..RN05) ou de validação; a mensagem é exibida ao usuário. */
public class RegraNegocioException extends Exception {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
