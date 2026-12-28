package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.ResumoDivergencias;
import com.danielmarques.payrecon.servico.ConsultaDivergencias;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

/**
 * Relatorio agregado de divergencias entre execucoes.
 *
 * Rota propria (divergencias/resumo) e nao um subcaminho de conciliacoes
 * porque o recurso nao e uma execucao: e a soma de todas elas.
 */
@RestController
@RequestMapping("/api/v1/divergencias")
public class ControladorDivergencias {

    private final ConsultaDivergencias consulta;

    public ControladorDivergencias(ConsultaDivergencias consulta) {
        this.consulta = consulta;
    }

    /**
     * As duas datas sao opcionais, mas andam juntas: uma sem a outra nao
     * define janela nenhuma e vira 400 em vez de ser ignorada em silencio.
     */
    @GetMapping("/resumo")
    public ResumoDivergencias resumo(
            @RequestParam(required = false) OffsetDateTime inicioPeriodo,
            @RequestParam(required = false) OffsetDateTime fimPeriodo) {

        if ((inicioPeriodo == null) != (fimPeriodo == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "informe inicioPeriodo e fimPeriodo juntos, ou nenhum dos dois");
        }

        return consulta.resumo(inicioPeriodo, fimPeriodo);
    }
}
