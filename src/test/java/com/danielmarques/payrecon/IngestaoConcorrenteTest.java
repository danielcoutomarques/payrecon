package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.servico.ServicoIngestao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * Verifica a idempotencia sob disputa real.
 *
 * Duas requisicoes manuais em sequencia, como foi feito na validacao manual,
 * exercitam o caminho facil: a segunda encontra a linha ja commitada. O caso
 * que importa em producao e outro, o das duas chegarem juntas, quando a
 * consulta previa de ambas ainda nao ve a escrita da outra. Este teste
 * dispara todas as threads no mesmo instante para cair exatamente nesse cenario.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class IngestaoConcorrenteTest {

    private static final int CONCORRENTES = 8;
    private static final int RODADAS = 20;
    private static final String PROVEDOR = "teste-concorrencia";

    @Autowired
    private ServicoIngestao servico;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void ingestoesSimultaneasDoMesmoEventoProduzemUmaLinha() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(CONCORRENTES);

        try {
            for (int rodada = 1; rodada <= RODADAS; rodada++) {
                String idExterno = "concorrente-" + UUID.randomUUID();
                String identificacao = "rodada " + rodada + " (" + idExterno + ")";

                CountDownLatch largada = new CountDownLatch(1);
                List<Future<ServicoIngestao.ResultadoIngestao>> futuros = new ArrayList<>();

                for (int i = 0; i < CONCORRENTES; i++) {
                    futuros.add(executor.submit(() -> {
                        largada.await();
                        return servico.ingerir(requisicao(idExterno));
                    }));
                }

                largada.countDown();

                int criadas = 0;
                List<UUID> ids = new ArrayList<>();
                for (Future<ServicoIngestao.ResultadoIngestao> futuro : futuros) {
                    ServicoIngestao.ResultadoIngestao resultado = futuro.get(30, TimeUnit.SECONDS);
                    ids.add(resultado.transacao().getId());
                    if (resultado.criada()) {
                        criadas++;
                    }
                }

                Integer linhas = jdbc.queryForObject(
                        "select count(*) from transacao_pagamento"
                                + " where provedor = ? and id_externo = ?",
                        Integer.class, PROVEDOR, idExterno);

                assertEquals(1, criadas,
                        identificacao + ": exatamente uma chamada deve criar a transacao");
                assertEquals(1, new HashSet<>(ids).size(),
                        identificacao + ": todas as chamadas devem devolver o mesmo id");
                assertEquals(Integer.valueOf(1), linhas,
                        identificacao + ": o banco deve manter uma unica linha");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private static RequisicaoIngestao requisicao(String idExterno) {
        return new RequisicaoIngestao(
                PROVEDOR,
                idExterno,
                new BigDecimal("199.90"),
                "BRL",
                SituacaoTransacao.CAPTURADA,
                OffsetDateTime.parse("2026-12-19T14:00:00-03:00")
        );
    }
}
