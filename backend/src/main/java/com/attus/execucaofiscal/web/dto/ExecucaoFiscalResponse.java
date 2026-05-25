package com.attus.execucaofiscal.web.dto;

import com.attus.execucaofiscal.domain.SituacaoExecucao;
import com.attus.execucaofiscal.domain.TipoTributo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExecucaoFiscalResponse(
        Long id,
        String numeroCda,
        String numeroProcesso,
        String contribuinte,
        String documento,
        TipoTributo tipoTributo,
        BigDecimal valorOriginal,
        LocalDate dataInscricao,
        SituacaoExecucao situacao,
        String observacoes,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
