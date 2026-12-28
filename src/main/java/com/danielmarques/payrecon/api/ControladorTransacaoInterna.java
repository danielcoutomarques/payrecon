package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.RespostaTransacao;
import com.danielmarques.payrecon.servico.ConsultaTransacaoInterna;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Leitura da fonte interna, o que foi importado pelo extrato CSV.
 *
 * Rota propria (transacoes-internas) em vez de um filtro em transacoes
 * porque as duas tabelas sao fontes distintas; juntar na mesma rota
 * esconderia qual lado respondeu.
 */
@RestController
@RequestMapping("/api/v1/transacoes-internas")
public class ControladorTransacaoInterna {

    private final ConsultaTransacaoInterna consulta;

    public ControladorTransacaoInterna(ConsultaTransacaoInterna consulta) {
        this.consulta = consulta;
    }

    @GetMapping
    public Page<RespostaTransacao> listar(@RequestParam(defaultValue = "0") int pagina,
                                          @RequestParam(defaultValue = "20") int tamanho) {
        return consulta.listar(pagina, Math.min(tamanho, 100));
    }
}
