package com.danielmarques.payrecon.dominio;

/** Como as duas fontes discordam sobre uma transacao dentro da janela. */
public enum TipoDivergencia {
    /** Existe no provedor e nao no sistema interno. */
    SOMENTE_PROVEDOR,
    /** Existe no sistema interno e nao no provedor. */
    SOMENTE_INTERNO,
    /** Existe nas duas, com valor diferente. */
    VALOR_DIVERGENTE,
    /** Existe nas duas, com situacao diferente. */
    SITUACAO_DIVERGENTE
}
