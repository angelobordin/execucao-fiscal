package com.attus.execucaofiscal.repository;

import com.attus.execucaofiscal.domain.ExecucaoFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ExecucaoFiscalRepository
        extends JpaRepository<ExecucaoFiscal, Long>, JpaSpecificationExecutor<ExecucaoFiscal> {

    boolean existsByNumeroCda(String numeroCda);
}
