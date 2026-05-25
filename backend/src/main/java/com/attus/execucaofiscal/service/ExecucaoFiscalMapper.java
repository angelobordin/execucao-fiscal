package com.attus.execucaofiscal.service;

import com.attus.execucaofiscal.domain.ExecucaoFiscal;
import com.attus.execucaofiscal.validation.DocumentoUtils;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalRequest;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalResponse;

final class ExecucaoFiscalMapper {

    private ExecucaoFiscalMapper() {
    }

    static ExecucaoFiscal novaEntidade(ExecucaoFiscalRequest req) {
        ExecucaoFiscal e = new ExecucaoFiscal();
        copiarCampos(e, req);
        return e;
    }

    // campos editaveis; situacao nao entra aqui (muda so pelo fluxo de transicao)
    static void copiarCampos(ExecucaoFiscal e, ExecucaoFiscalRequest req) {
        e.setNumeroCda(req.numeroCda());
        e.setNumeroProcesso(vazioParaNulo(req.numeroProcesso()));
        e.setContribuinte(req.contribuinte());
        e.setDocumento(DocumentoUtils.somenteDigitos(req.documento()));
        e.setTipoTributo(req.tipoTributo());
        e.setValorOriginal(req.valorOriginal());
        e.setDataInscricao(req.dataInscricao());
        e.setObservacoes(vazioParaNulo(req.observacoes()));
    }

    static ExecucaoFiscalResponse toResponse(ExecucaoFiscal e) {
        return new ExecucaoFiscalResponse(
                e.getId(),
                e.getNumeroCda(),
                e.getNumeroProcesso(),
                e.getContribuinte(),
                e.getDocumento(),
                e.getTipoTributo(),
                e.getValorOriginal(),
                e.getDataInscricao(),
                e.getSituacao(),
                e.getObservacoes(),
                e.getCriadoEm(),
                e.getAtualizadoEm()
        );
    }

    private static String vazioParaNulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
