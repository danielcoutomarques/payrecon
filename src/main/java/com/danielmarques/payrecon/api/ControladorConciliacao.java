package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.RequisicaoConciliacao;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** Executa uma conciliacao dentro de uma janela e grava o resultado. */
@RestController
@RequestMapping("/api/v1/conciliacoes")
public class ControladorConciliacao {

    private final ServicoConciliacao servico;

    public ControladorConciliacao(ServicoConciliacao servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<RespostaConciliacao> conciliar(@Valid @RequestBody RequisicaoConciliacao requisicao) {
        RespostaConciliacao resposta = servico.conciliar(
                requisicao.inicioPeriodo(), requisicao.fimPeriodo());
        return ResponseEntity.created(URI.create("/api/v1/conciliacoes/" + resposta.execucaoId()))
                .body(resposta);
    }
}
