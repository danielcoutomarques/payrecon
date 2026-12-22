package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.RequisicaoConciliacao;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/** Executa uma conciliacao e permite reler uma execucao ja gravada. */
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

    @GetMapping("/{id}")
    public ResponseEntity<RespostaConciliacao> buscar(@PathVariable UUID id) {
        return ResponseEntity.of(servico.buscar(id));
    }
}
