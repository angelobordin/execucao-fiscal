package com.attus.execucaofiscal.web;

import com.attus.execucaofiscal.TestcontainersConfiguration;
import com.attus.execucaofiscal.repository.ExecucaoFiscalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ExecucaoFiscalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExecucaoFiscalRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    private String corpo(String numeroCda, String documento, String tipoTributo, String valor, String situacaoData) {
        return """
                {
                  "numeroCda": "%s",
                  "contribuinte": "Joao da Silva",
                  "documento": "%s",
                  "tipoTributo": "%s",
                  "valorOriginal": %s,
                  "dataInscricao": "%s"
                }
                """.formatted(numeroCda, documento, tipoTributo, valor, situacaoData);
    }

    @Test
    void deveCriarEBuscarExecucaoFiscal() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-2026-1", "11144477735", "IPTU", "1500.00", "2026-01-10")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao", is("INSCRITA")))
                .andReturn();

        Long id = repository.findAll().get(0).getId();
        mockMvc.perform(get("/api/execucoes-fiscais/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCda", is("CDA-2026-1")))
                .andExpect(jsonPath("$.documento", is("11144477735")));
    }

    @Test
    void deveRejeitarDocumentoInvalidoCom400() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-X", "123", "ISS", "10.00", "2026-01-10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo", is("documento")));
    }

    @Test
    void deveRejeitarValorZeroCom400() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-X", "11144477735", "ISS", "0", "2026-01-10")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCdaDuplicadaCom409() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-DUP", "11144477735", "IPTU", "100.00", "2026-01-10")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-DUP", "11222333000181", "ISS", "200.00", "2026-01-10")))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAlterarSituacaoQuandoTransicaoEhValida() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-T1", "11144477735", "IPTU", "100.00", "2026-01-10")))
                .andExpect(status().isCreated());
        Long id = repository.findAll().get(0).getId();

        mockMvc.perform(patch("/api/execucoes-fiscais/" + id + "/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novaSituacao\":\"AJUIZADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao", is("AJUIZADA")));
    }

    @Test
    void deveRejeitarTransicaoInvalidaCom409() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-T2", "11144477735", "IPTU", "100.00", "2026-01-10")))
                .andExpect(status().isCreated());
        Long id = repository.findAll().get(0).getId();

        mockMvc.perform(patch("/api/execucoes-fiscais/" + id + "/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novaSituacao\":\"QUITADA\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void deveFiltrarPorSituacaoNaListagem() throws Exception {
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-L1", "11144477735", "IPTU", "100.00", "2026-01-10")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/execucoes-fiscais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("CDA-L2", "11222333000181", "ISS", "200.00", "2026-01-11")))
                .andExpect(status().isCreated());

        // ambas nascem INSCRITA; ajuiza so a primeira
        Long id = repository.findAll().stream()
                .filter(e -> e.getNumeroCda().equals("CDA-L1")).findFirst().orElseThrow().getId();
        mockMvc.perform(patch("/api/execucoes-fiscais/" + id + "/situacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novaSituacao\":\"AJUIZADA\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/execucoes-fiscais")
                        .param("situacao", "AJUIZADA")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()", is(1)))
                .andExpect(jsonPath("$.content[0].numeroCda", is("CDA-L1")))
                .andExpect(jsonPath("$.page.totalElements", is(1)));
    }
}
