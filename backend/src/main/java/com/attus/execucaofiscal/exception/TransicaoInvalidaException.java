package com.attus.execucaofiscal.exception;

import com.attus.execucaofiscal.domain.SituacaoExecucao;

public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(SituacaoExecucao de, SituacaoExecucao para) {
        super("transicao de situacao invalida: de " + de + " para " + para);
    }
}
