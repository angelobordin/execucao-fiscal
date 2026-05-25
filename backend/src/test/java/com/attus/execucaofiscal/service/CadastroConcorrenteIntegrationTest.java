package com.attus.execucaofiscal.service;

import com.attus.execucaofiscal.TestcontainersConfiguration;
import com.attus.execucaofiscal.domain.TipoTributo;
import com.attus.execucaofiscal.exception.NumeroCdaDuplicadoException;
import com.attus.execucaofiscal.repository.ExecucaoFiscalRepository;
import com.attus.execucaofiscal.web.dto.ExecucaoFiscalRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reproduz a condicao de corrida no cadastro de CDA: varias requisicoes com o
 * mesmo numeroCda disparadas ao mesmo tempo. So uma deve persistir; as demais
 * tem que virar conflito (409), nunca duplicata no banco nem 500.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CadastroConcorrenteIntegrationTest {

    private static final int THREADS = 8;

    @Autowired
    private ExecucaoFiscalService service;

    @Autowired
    private ExecucaoFiscalRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void cadastrosSimultaneosComMesmaCdaGeramUmUnicoRegistro() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch prontos = new CountDownLatch(THREADS);
        CountDownLatch largada = new CountDownLatch(1);
        AtomicInteger sucessos = new AtomicInteger();
        AtomicInteger conflitos = new AtomicInteger();
        List<Future<?>> tarefas = new ArrayList<>();

        for (int i = 0; i < THREADS; i++) {
            tarefas.add(pool.submit(() -> {
                prontos.countDown();
                largada.await();
                try {
                    service.criar(novaRequest("CDA-CORRIDA-1"));
                    sucessos.incrementAndGet();
                } catch (NumeroCdaDuplicadoException e) {
                    conflitos.incrementAndGet();
                }
                return null;
            }));
        }

        prontos.await();
        largada.countDown();
        for (Future<?> t : tarefas) {
            t.get();
        }
        pool.shutdown();

        assertThat(sucessos.get()).isEqualTo(1);
        assertThat(conflitos.get()).isEqualTo(THREADS - 1);
        assertThat(repository.count()).isEqualTo(1);
    }

    private ExecucaoFiscalRequest novaRequest(String numeroCda) {
        return new ExecucaoFiscalRequest(numeroCda, null, "Contribuinte Concorrente", "11144477735",
                TipoTributo.IPTU, new BigDecimal("1000.00"), LocalDate.of(2026, 1, 15), null);
    }
}
