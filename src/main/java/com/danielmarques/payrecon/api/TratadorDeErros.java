package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.servico.CabecalhoInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.UncheckedIOException;
import java.util.stream.Collectors;

/**
 * Erros de entrada no formato ProblemDetail (RFC 9457).
 *
 * Todo erro causado pela requisicao do cliente sai daqui, com titulo e
 * detalhe legiveis e sem stack trace. Nenhum controlador precisa montar
 * ProblemDetail na mao; eles delegam e deixam a excecao subir.
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException excecao) {
        String detalhe = excecao.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return problema(detalhe);
    }

    @ExceptionHandler(CabecalhoInvalidoException.class)
    public ProblemDetail tratarCabecalhoInvalido(CabecalhoInvalidoException excecao) {
        return problema(excecao.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarArgumentoInvalido(IllegalArgumentException excecao) {
        return problema(excecao.getMessage());
    }

    @ExceptionHandler(UncheckedIOException.class)
    public ProblemDetail tratarLeituraDeArquivo(UncheckedIOException excecao) {
        return problema("nao foi possivel ler o arquivo");
    }

    private static ProblemDetail problema(String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
        problema.setTitle("Requisicao invalida");
        return problema;
    }
}
