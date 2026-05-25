package com.attus.execucaofiscal.exception;

public class NumeroCdaDuplicadoException extends RuntimeException {

    public NumeroCdaDuplicadoException(String numeroCda) {
        super("ja existe uma execucao fiscal com a CDA " + numeroCda);
    }
}
