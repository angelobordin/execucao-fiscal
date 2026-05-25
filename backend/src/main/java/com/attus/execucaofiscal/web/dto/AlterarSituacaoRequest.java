package com.attus.execucaofiscal.web.dto;

import com.attus.execucaofiscal.domain.SituacaoExecucao;
import jakarta.validation.constraints.NotNull;

public record AlterarSituacaoRequest(
        @NotNull(message = "nova situacao e obrigatoria")
        SituacaoExecucao novaSituacao
) {
}
