package com.attus.execucaofiscal.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResposta(
        OffsetDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String path,
        List<CampoComErro> campos
) {

    public record CampoComErro(String campo, String mensagem) {
    }
}
