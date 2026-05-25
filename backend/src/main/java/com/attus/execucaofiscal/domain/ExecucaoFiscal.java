package com.attus.execucaofiscal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "execucao_fiscal")
@Getter
@Setter
public class ExecucaoFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cda", nullable = false, length = 50)
    private String numeroCda;

    @Column(name = "numero_processo", length = 30)
    private String numeroProcesso;

    @Column(nullable = false, length = 200)
    private String contribuinte;

    // CPF ou CNPJ apenas com digitos, sem mascara
    @Column(nullable = false, length = 14)
    private String documento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_tributo", nullable = false, length = 20)
    private TipoTributo tipoTributo;

    @Column(name = "valor_original", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorOriginal;

    @Column(name = "data_inscricao", nullable = false)
    private LocalDate dataInscricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoExecucao situacao;

    @Column(length = 1000)
    private String observacoes;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
}
