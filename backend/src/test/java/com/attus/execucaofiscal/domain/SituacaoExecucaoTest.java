package com.attus.execucaofiscal.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SituacaoExecucaoTest {

    @Test
    void inscritaPodeAjuizarOuCancelar() {
        assertThat(SituacaoExecucao.INSCRITA.podeIrPara(SituacaoExecucao.AJUIZADA)).isTrue();
        assertThat(SituacaoExecucao.INSCRITA.podeIrPara(SituacaoExecucao.CANCELADA)).isTrue();
    }

    @Test
    void inscritaNaoVaiDiretoParaQuitada() {
        assertThat(SituacaoExecucao.INSCRITA.podeIrPara(SituacaoExecucao.QUITADA)).isFalse();
    }

    @Test
    void suspensaVoltaParaCobranca() {
        assertThat(SituacaoExecucao.SUSPENSA.podeIrPara(SituacaoExecucao.EM_COBRANCA)).isTrue();
    }

    @Test
    void quitadaEhTerminal() {
        assertThat(SituacaoExecucao.QUITADA.transicoesPermitidas()).isEmpty();
        assertThat(SituacaoExecucao.QUITADA.podeIrPara(SituacaoExecucao.INSCRITA)).isFalse();
    }

    @Test
    void canceladaEExtintaSaoTerminais() {
        assertThat(SituacaoExecucao.CANCELADA.transicoesPermitidas()).isEmpty();
        assertThat(SituacaoExecucao.EXTINTA.transicoesPermitidas()).isEmpty();
    }
}
