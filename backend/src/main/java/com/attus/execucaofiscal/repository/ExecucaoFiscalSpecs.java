package com.attus.execucaofiscal.repository;

import com.attus.execucaofiscal.domain.ExecucaoFiscal;
import com.attus.execucaofiscal.domain.SituacaoExecucao;
import com.attus.execucaofiscal.domain.TipoTributo;
import org.springframework.data.jpa.domain.Specification;

public final class ExecucaoFiscalSpecs {

    private ExecucaoFiscalSpecs() {
    }

    public static Specification<ExecucaoFiscal> comSituacao(SituacaoExecucao situacao) {
        return (root, query, cb) -> situacao == null ? null : cb.equal(root.get("situacao"), situacao);
    }

    public static Specification<ExecucaoFiscal> comDocumento(String documento) {
        return (root, query, cb) ->
                (documento == null || documento.isBlank()) ? null : cb.equal(root.get("documento"), documento);
    }

    public static Specification<ExecucaoFiscal> comTipoTributo(TipoTributo tipoTributo) {
        return (root, query, cb) -> tipoTributo == null ? null : cb.equal(root.get("tipoTributo"), tipoTributo);
    }
}
