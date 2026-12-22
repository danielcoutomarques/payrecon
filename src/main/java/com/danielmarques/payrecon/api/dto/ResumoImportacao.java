package com.danielmarques.payrecon.api.dto;

import java.util.List;

/** Resultado de uma importacao. repetidas sao linhas que ja existiam no banco. */
public record ResumoImportacao(
        int linhasLidas,
        int criadas,
        int repetidas,
        int invalidas,
        List<ErroImportacao> erros
) {
}
