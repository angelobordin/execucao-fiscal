package com.attus.execucaofiscal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DocumentoValidator.class)
public @interface Documento {

    String message() default "documento invalido (informe um CPF ou CNPJ valido)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
