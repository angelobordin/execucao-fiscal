package com.attus.execucaofiscal.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentoUtilsTest {

    @Test
    void aceitaCpfValidoComOuSemMascara() {
        assertThat(DocumentoUtils.isValido("111.444.777-35")).isTrue();
        assertThat(DocumentoUtils.isValido("11144477735")).isTrue();
    }

    @Test
    void rejeitaCpfComDigitoVerificadorErrado() {
        assertThat(DocumentoUtils.isValido("111.444.777-00")).isFalse();
    }

    @Test
    void rejeitaCpfComTodosOsDigitosIguais() {
        assertThat(DocumentoUtils.isValido("111.111.111-11")).isFalse();
    }

    @Test
    void aceitaCnpjValidoComOuSemMascara() {
        assertThat(DocumentoUtils.isValido("11.222.333/0001-81")).isTrue();
        assertThat(DocumentoUtils.isValido("11222333000181")).isTrue();
    }

    @Test
    void rejeitaCnpjComDigitoVerificadorErrado() {
        assertThat(DocumentoUtils.isValido("11.222.333/0001-00")).isFalse();
    }

    @Test
    void rejeitaTamanhoInvalidoENulo() {
        assertThat(DocumentoUtils.isValido("123")).isFalse();
        assertThat(DocumentoUtils.isValido(null)).isFalse();
    }
}
