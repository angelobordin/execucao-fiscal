package com.attus.execucaofiscal.web;

import com.attus.execucaofiscal.exception.NumeroCdaDuplicadoException;
import com.attus.execucaofiscal.exception.RecursoNaoEncontradoException;
import com.attus.execucaofiscal.exception.TransicaoInvalidaException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex,
                                                        HttpServletRequest req) {
        List<ErroResposta.CampoComErro> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErroResposta.CampoComErro(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return montar(HttpStatus.BAD_REQUEST, "dados invalidos", req, campos);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResposta> tratarRequisicaoMalformada(Exception ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, "requisicao malformada ou valor invalido", req, null);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException ex,
                                                            HttpServletRequest req) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    @ExceptionHandler({NumeroCdaDuplicadoException.class, TransicaoInvalidaException.class})
    public ResponseEntity<ErroResposta> tratarConflito(RuntimeException ex, HttpServletRequest req) {
        return montar(HttpStatus.CONFLICT, ex.getMessage(), req, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarInesperado(Exception ex, HttpServletRequest req) {
        log.error("erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
        return montar(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno inesperado", req, null);
    }

    private ResponseEntity<ErroResposta> montar(HttpStatus status, String mensagem, HttpServletRequest req,
                                                List<ErroResposta.CampoComErro> campos) {
        ErroResposta corpo = new ErroResposta(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                req.getRequestURI(),
                campos
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
