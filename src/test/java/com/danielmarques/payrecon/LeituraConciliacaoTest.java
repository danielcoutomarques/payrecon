package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import com.danielmarques.payrecon.servico.ServicoIngestao;
import com.danielmarques.payrecon.servico.ServicoIngestaoInterna;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LeituraConciliacaoTest {

    private static final OffsetDateTime INICIO = OffsetDateTime.parse("2021-04-01T00:00:00-03:00");
    private static final OffsetDateTime FIM = OffsetDateTime.parse("2021-04-02T00:00:00-03:00");
    private static final OffsetDateTime QUANDO = OffsetDateTime.parse("2021-04-01T12:00:00-03:00");

    @Autowired
    private ServicoIngestao provedor;

    @Autowired
    private ServicoIngestaoInterna interno;

    @Autowired
    private ServicoConciliacao conciliacao;

    @Test
    void leDeVoltaAExecucaoGravada() {
        String p = "leitura-" + UUID.randomUUID().toString().substring(0, 6);

        provedor.ingerir(req(p, "L1", "100.00", SituacaoTransacao.CAPTURADA));
        interno.ingerir(req(p, "L1", "100.00", SituacaoTransacao.CAPTURADA));
        provedor.ingerir(req(p, "L2", "200.00", SituacaoTransacao.CAPTURADA));
        interno.ingerir(req(p, "L3", "300.00", SituacaoTransacao.CAPTURADA));

        RespostaConciliacao criada = conciliacao.conciliar(INICIO, FIM);
        Optional<RespostaConciliacao> lida = conciliacao.buscar(criada.execucaoId());

        assertTrue(lida.isPresent());
        RespostaConciliacao execucao = lida.get();

        assertEquals(criada.execucaoId(), execucao.execucaoId());
        assertEquals(criada.totalConciliadas(), execucao.totalConciliadas());
        assertEquals(criada.totalDivergentes(), execucao.totalDivergentes());
        assertTrue(criada.inicioPeriodo().isEqual(execucao.inicioPeriodo()));
        assertTrue(criada.fimPeriodo().isEqual(execucao.fimPeriodo()));
        assertEquals(new HashSet<>(criada.divergencias()), new HashSet<>(execucao.divergencias()));
    }

    @Test
    void execucaoInexistenteDevolveVazio() {
        assertTrue(conciliacao.buscar(UUID.randomUUID()).isEmpty());
    }

    private static RequisicaoIngestao req(String provedor, String idExterno, String valor,
                                          SituacaoTransacao situacao) {
        return new RequisicaoIngestao(provedor, idExterno, new BigDecimal(valor),
                "BRL", situacao, QUANDO);
    }
}
