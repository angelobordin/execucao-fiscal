package com.attus.execucaofiscal.service;

import com.attus.execucaofiscal.domain.ExecucaoFiscal;
import com.attus.execucaofiscal.domain.SituacaoExecucao;
import com.attus.execucaofiscal.domain.TipoTributo;
import com.attus.execucaofiscal.exception.NumeroCdaDuplicadoException;
import com.attus.execucaofiscal.exception.RecursoNaoEncontradoException;
import com.attus.execucaofiscal.exception.TransicaoInvalidaException;
import com.attus.execucaofiscal.repository.ExecucaoFiscalRepository;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalRequest;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExecucaoFiscalServiceTest {

    @Mock
    private ExecucaoFiscalRepository repository;

    @InjectMocks
    private ExecucaoFiscalService service;

    @Test
    void criarDeveSalvarComSituacaoInscrita() {
        when(repository.existsByNumeroCda("CDA-1")).thenReturn(false);
        when(repository.saveAndFlush(any())).thenAnswer(inv -> {
            ExecucaoFiscal e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        ExecucaoFiscalResponse resp = service.criar(requestValido("CDA-1"));

        assertThat(resp.id()).isEqualTo(10L);
        assertThat(resp.situacao()).isEqualTo(SituacaoExecucao.INSCRITA);
        // documento deve ser persistido so com digitos
        assertThat(resp.documento()).isEqualTo("11144477735");
    }

    @Test
    void criarComCdaDuplicadaDeveFalhar() {
        when(repository.existsByNumeroCda("CDA-1")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(requestValido("CDA-1")))
                .isInstanceOf(NumeroCdaDuplicadoException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void alterarSituacaoValidaDeveAtualizar() {
        ExecucaoFiscal existente = entidade(SituacaoExecucao.INSCRITA);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExecucaoFiscalResponse resp = service.alterarSituacao(1L, SituacaoExecucao.AJUIZADA);

        assertThat(resp.situacao()).isEqualTo(SituacaoExecucao.AJUIZADA);
    }

    @Test
    void alterarSituacaoInvalidaDeveFalhar() {
        ExecucaoFiscal existente = entidade(SituacaoExecucao.QUITADA);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.alterarSituacao(1L, SituacaoExecucao.INSCRITA))
                .isInstanceOf(TransicaoInvalidaException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void buscarInexistenteDeveFalhar() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    private ExecucaoFiscalRequest requestValido(String numeroCda) {
        return new ExecucaoFiscalRequest(numeroCda, null, "Joao da Silva", "111.444.777-35",
                TipoTributo.IPTU, new BigDecimal("1500.00"), LocalDate.of(2026, 1, 10), null);
    }

    private ExecucaoFiscal entidade(SituacaoExecucao situacao) {
        ExecucaoFiscal e = new ExecucaoFiscal();
        e.setId(1L);
        e.setNumeroCda("CDA-1");
        e.setContribuinte("Joao");
        e.setDocumento("11144477735");
        e.setTipoTributo(TipoTributo.IPTU);
        e.setValorOriginal(new BigDecimal("1500.00"));
        e.setDataInscricao(LocalDate.of(2026, 1, 10));
        e.setSituacao(situacao);
        return e;
    }
}
