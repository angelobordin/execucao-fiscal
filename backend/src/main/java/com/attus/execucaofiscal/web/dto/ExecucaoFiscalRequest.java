package com.attus.execucaofiscal.web.dto;

import com.attus.execucaofiscal.domain.TipoTributo;
import com.attus.execucaofiscal.validation.Documento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExecucaoFiscalRequest(

        @NotBlank(message = "numero da CDA e obrigatorio")
        @Size(max = 50)
        String numeroCda,

        // so existe depois do ajuizamento; quando vier, valida o padrao CNJ basico
        @Pattern(
                regexp = "(\\d{7}-\\d{2}\\.\\d{4}\\.\\d\\.\\d{2}\\.\\d{4})?",
                message = "numero de processo fora do padrao CNJ"
        )
        @Size(max = 30)
        String numeroProcesso,

        @NotBlank(message = "contribuinte e obrigatorio")
        @Size(max = 200)
        String contribuinte,

        @NotBlank(message = "documento e obrigatorio")
        @Documento
        String documento,

        @NotNull(message = "tipo de tributo e obrigatorio")
        TipoTributo tipoTributo,

        @NotNull(message = "valor original e obrigatorio")
        @DecimalMin(value = "0.01", message = "valor original deve ser maior que zero")
        BigDecimal valorOriginal,

        @NotNull(message = "data de inscricao e obrigatoria")
        @PastOrPresent(message = "data de inscricao nao pode ser futura")
        LocalDate dataInscricao,

        @Size(max = 1000)
        String observacoes
) {
}
