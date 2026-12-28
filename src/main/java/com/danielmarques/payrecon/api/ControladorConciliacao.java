package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.RequisicaoConciliacao;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.api.dto.ResumoExecucaoConciliacao;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/** Executa uma conciliacao, lista o historico e relê uma execucao por id. */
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

    @GetMapping
    public Page<ResumoExecucaoConciliacao> listar(@RequestParam(defaultValue = "0") int pagina,
                                                  @RequestParam(defaultValue = "20") int tamanho) {
        return servico.listar(pagina, Math.min(tamanho, 100));
    }
}
