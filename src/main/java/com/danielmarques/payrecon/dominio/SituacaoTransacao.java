package com.danielmarques.payrecon.dominio;

/**
 * Situacao de uma transacao ao longo do ciclo de vida no provedor.
 * O valor e gravado como texto no banco (EnumType.STRING) para que a
 * leitura direta da tabela continue legivel e para que reordenar o enum
 * no codigo nao corrompa os dados ja existentes.
 */
public enum SituacaoTransacao {
    PENDENTE,
    AUTORIZADA,
    CAPTURADA,
    ESTORNADA,
    RECUSADA
}
