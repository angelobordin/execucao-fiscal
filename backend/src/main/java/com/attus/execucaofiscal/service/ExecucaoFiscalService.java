package com.attus.execucaofiscal.service;

import com.attus.execucaofiscal.domain.ExecucaoFiscal;
import com.attus.execucaofiscal.domain.SituacaoExecucao;
import com.attus.execucaofiscal.domain.TipoTributo;
import com.attus.execucaofiscal.exception.NumeroCdaDuplicadoException;
import com.attus.execucaofiscal.exception.RecursoNaoEncontradoException;
import com.attus.execucaofiscal.exception.TransicaoInvalidaException;
import com.attus.execucaofiscal.repository.ExecucaoFiscalRepository;
import com.attus.execucaofiscal.repository.ExecucaoFiscalSpecs;
import com.attus.execucaofiscal.validation.DocumentoUtils;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalRequest;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExecucaoFiscalService {

    private static final Logger log = LoggerFactory.getLogger(ExecucaoFiscalService.class);

    private final ExecucaoFiscalRepository repository;

    public ExecucaoFiscalService(ExecucaoFiscalRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ExecucaoFiscalResponse criar(ExecucaoFiscalRequest req) {
        if (repository.existsByNumeroCda(req.numeroCda())) {
            throw new NumeroCdaDuplicadoException(req.numeroCda());
        }
        ExecucaoFiscal entidade = ExecucaoFiscalMapper.novaEntidade(req);
        entidade.setSituacao(SituacaoExecucao.INSCRITA);
        try {
            // saveAndFlush pra a violacao de unicidade estourar aqui dentro, e nao so no commit
            ExecucaoFiscal salvo = repository.saveAndFlush(entidade);
            log.info("execucao fiscal criada id={} cda={} situacao={}",
                    salvo.getId(), salvo.getNumeroCda(), salvo.getSituacao());
            return ExecucaoFiscalMapper.toResponse(salvo);
        } catch (DataIntegrityViolationException e) {
            // duas requisicoes passaram pelo existsBy e tentaram gravar a mesma CDA
            log.warn("conflito de cda concorrente cda={}", req.numeroCda());
            throw new NumeroCdaDuplicadoException(req.numeroCda());
        }
    }

    @Transactional(readOnly = true)
    public ExecucaoFiscalResponse buscarPorId(Long id) {
        return ExecucaoFiscalMapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Page<ExecucaoFiscalResponse> listar(SituacaoExecucao situacao, String documento,
                                               TipoTributo tipoTributo, Pageable pageable) {
        Specification<ExecucaoFiscal> spec = Specification.allOf(
                ExecucaoFiscalSpecs.comSituacao(situacao),
                ExecucaoFiscalSpecs.comDocumento(DocumentoUtils.somenteDigitos(documento)),
                ExecucaoFiscalSpecs.comTipoTributo(tipoTributo)
        );
        return repository.findAll(spec, pageable).map(ExecucaoFiscalMapper::toResponse);
    }

    @Transactional
    public ExecucaoFiscalResponse editar(Long id, ExecucaoFiscalRequest req) {
        ExecucaoFiscal entidade = buscarEntidade(id);
        if (!entidade.getNumeroCda().equals(req.numeroCda())
                && repository.existsByNumeroCda(req.numeroCda())) {
            throw new NumeroCdaDuplicadoException(req.numeroCda());
        }
        ExecucaoFiscalMapper.copiarCampos(entidade, req);
        ExecucaoFiscal salvo = repository.save(entidade);
        log.info("execucao fiscal editada id={} cda={}", salvo.getId(), salvo.getNumeroCda());
        return ExecucaoFiscalMapper.toResponse(salvo);
    }

    @Transactional
    public ExecucaoFiscalResponse alterarSituacao(Long id, SituacaoExecucao novaSituacao) {
        ExecucaoFiscal entidade = buscarEntidade(id);
        SituacaoExecucao atual = entidade.getSituacao();
        if (!atual.podeIrPara(novaSituacao)) {
            log.warn("transicao de situacao rejeitada id={} de={} para={}", id, atual, novaSituacao);
            throw new TransicaoInvalidaException(atual, novaSituacao);
        }
        entidade.setSituacao(novaSituacao);
        ExecucaoFiscal salvo = repository.save(entidade);
        log.info("situacao alterada id={} de={} para={}", id, atual, novaSituacao);
        return ExecucaoFiscalMapper.toResponse(salvo);
    }

    private ExecucaoFiscal buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("execucao fiscal " + id + " nao encontrada"));
    }
}
