package com.attus.execucaofiscal.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DocumentoValidator implements ConstraintValidator<Documento, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // campo vazio fica a cargo do @NotBlank pra nao duplicar mensagem
        if (value == null || value.isBlank()) {
            return true;
        }
        return DocumentoUtils.isValido(value);
    }
}
