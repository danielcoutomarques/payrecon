package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.TratadorDeErros;
import com.danielmarques.payrecon.servico.CabecalhoInvalidoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TratadorDeErrosTest {

    private final TratadorDeErros tratador = new TratadorDeErros();

    @Test
    void cabecalhoInvalidoViraProblemaComDetalhe() {
        ProblemDetail problema = tratador.tratarCabecalhoInvalido(
                new CabecalhoInvalidoException("cabecalho deve ser: x"));
        assertEquals(400, problema.getStatus());
        assertEquals("Requisicao invalida", problema.getTitle());
        assertEquals("cabecalho deve ser: x", problema.getDetail());
    }
}
