package com.attus.execucaofiscal.validation;

/**
 * Validacao de CPF/CNPJ pelo digito verificador. Mantido sem dependencia externa
 * pra nao trazer lib so por causa disso.
 */
public final class DocumentoUtils {

    private DocumentoUtils() {
    }

    public static String somenteDigitos(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }

    public static boolean isValido(String documento) {
        String d = somenteDigitos(documento);
        if (d == null) {
            return false;
        }
        if (d.length() == 11) {
            return isCpfValido(d);
        }
        if (d.length() == 14) {
            return isCnpjValido(d);
        }
        return false;
    }

    public static boolean isCpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        int dv1 = calculaDigito(cpf, 9, 10);
        int dv2 = calculaDigito(cpf, 10, 11);
        return dv1 == (cpf.charAt(9) - '0') && dv2 == (cpf.charAt(10) - '0');
    }

    public static boolean isCnpjValido(String cnpj) {
        if (cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int dv1 = calculaDigitoCnpj(cnpj, pesos1);
        int dv2 = calculaDigitoCnpj(cnpj, pesos2);
        return dv1 == (cnpj.charAt(12) - '0') && dv2 == (cnpj.charAt(13) - '0');
    }

    // peso decrescente classico do CPF (de "inicio" ate 2)
    private static int calculaDigito(String cpf, int qtdDigitos, int pesoInicial) {
        int soma = 0;
        int peso = pesoInicial;
        for (int i = 0; i < qtdDigitos; i++) {
            soma += (cpf.charAt(i) - '0') * peso;
            peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static int calculaDigitoCnpj(String cnpj, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (cnpj.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
