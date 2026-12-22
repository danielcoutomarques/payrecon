package com.danielmarques.payrecon.api.dto;

/** Linha do arquivo que nao pode ser ingerida, com o numero e o motivo. */
public record ErroImportacao(int linha, String motivo) {
}
