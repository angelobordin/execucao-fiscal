package com.attus.execucaofiscal.domain;

import java.util.EnumSet;
import java.util.Set;

public enum SituacaoExecucao {
    INSCRITA,
    AJUIZADA,
    EM_COBRANCA,
    SUSPENSA,
    QUITADA,
    CANCELADA,
    EXTINTA;

    public Set<SituacaoExecucao> transicoesPermitidas() {
        return switch (this) {
            case INSCRITA -> EnumSet.of(AJUIZADA, CANCELADA);
            case AJUIZADA -> EnumSet.of(EM_COBRANCA, SUSPENSA, EXTINTA);
            case EM_COBRANCA -> EnumSet.of(QUITADA, SUSPENSA, EXTINTA);
            case SUSPENSA -> EnumSet.of(EM_COBRANCA);
            // quitada, cancelada e extinta sao situacoes terminais
            case QUITADA, CANCELADA, EXTINTA -> EnumSet.noneOf(SituacaoExecucao.class);
        };
    }

    public boolean podeIrPara(SituacaoExecucao destino) {
        return transicoesPermitidas().contains(destino);
    }
}
