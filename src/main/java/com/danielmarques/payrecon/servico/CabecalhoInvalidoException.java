package com.danielmarques.payrecon.servico;

/** Arquivo sem o cabecalho esperado. Falha antes de processar qualquer linha. */
public class CabecalhoInvalidoException extends RuntimeException {

    public CabecalhoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
