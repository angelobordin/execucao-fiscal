package com.attus.execucaofiscal.web;

import com.attus.execucaofiscal.domain.SituacaoExecucao;
import com.attus.execucaofiscal.domain.TipoTributo;
import com.attus.execucaofiscal.service.ExecucaoFiscalService;
import com.attus.execucaofiscal.web.dto.AlterarSituacaoRequest;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalRequest;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/execucoes-fiscais")
@Tag(name = "Execucoes Fiscais", description = "Cadastro e acompanhamento de inscricoes em divida ativa")
public class ExecucaoFiscalController {

    private final ExecucaoFiscalService service;

    public ExecucaoFiscalController(ExecucaoFiscalService service) {
        this.service = service;
    }

    @Operation(summary = "Cria uma inscricao em divida ativa")
    @PostMapping
    public ResponseEntity<ExecucaoFiscalResponse> criar(@Valid @RequestBody ExecucaoFiscalRequest req,
                                                        UriComponentsBuilder uriBuilder) {
        ExecucaoFiscalResponse criada = service.criar(req);
        URI uri = uriBuilder.path("/api/execucoes-fiscais/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @Operation(summary = "Busca uma execucao fiscal pelo id")
    @GetMapping("/{id}")
    public ExecucaoFiscalResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Lista execucoes fiscais com filtros opcionais e paginacao")
    @GetMapping
    public PagedModel<ExecucaoFiscalResponse> listar(
            @RequestParam(required = false) SituacaoExecucao situacao,
            @RequestParam(required = false) String documento,
            @RequestParam(required = false) TipoTributo tipoTributo,
            @PageableDefault(size = 10, sort = "dataInscricao") Pageable pageable) {
        Page<ExecucaoFiscalResponse> pagina = service.listar(situacao, documento, tipoTributo, pageable);
        return new PagedModel<>(pagina);
    }

    @Operation(summary = "Edita os dados de uma execucao fiscal")
    @PutMapping("/{id}")
    public ExecucaoFiscalResponse editar(@PathVariable Long id,
                                         @Valid @RequestBody ExecucaoFiscalRequest req) {
        return service.editar(id, req);
    }

    @Operation(summary = "Altera a situacao seguindo as regras do fluxo de execucao fiscal")
    @PatchMapping("/{id}/situacao")
    public ExecucaoFiscalResponse alterarSituacao(@PathVariable Long id,
                                                  @Valid @RequestBody AlterarSituacaoRequest req) {
        return service.alterarSituacao(id, req.novaSituacao());
    }
}
