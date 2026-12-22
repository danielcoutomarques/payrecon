package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.dominio.TipoDivergencia;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import com.danielmarques.payrecon.servico.ServicoIngestao;
import com.danielmarques.payrecon.servico.ServicoIngestaoInterna;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ConciliacaoTest {

    private static final OffsetDateTime INICIO = OffsetDateTime.parse("2021-03-01T00:00:00-03:00");
    private static final OffsetDateTime FIM = OffsetDateTime.parse("2021-03-02T00:00:00-03:00");

    @Autowired
    private ServicoIngestao provedor;

    @Autowired
    private ServicoIngestaoInterna interno;

    @Autowired
    private ServicoConciliacao conciliacao;

    @Test
    void encontraOsQuatroTiposDeDivergenciaEDeclaraAsConciliadas() {
        String p = "conc-" + UUID.randomUUID().toString().substring(0, 6);
        OffsetDateTime quando = OffsetDateTime.parse("2021-03-01T12:00:00-03:00");

        // A: igual nas duas fontes -> conciliada
        provedor.ingerir(req(p, "A", "100.00", SituacaoTransacao.CAPTURADA, quando));
        interno.ingerir(req(p, "A", "100.00", SituacaoTransacao.CAPTURADA, quando));

        // B: so no provedor
        provedor.ingerir(req(p, "B", "200.00", SituacaoTransacao.CAPTURADA, quando));

        // C: valor diferente
        provedor.ingerir(req(p, "C", "300.00", SituacaoTransacao.CAPTURADA, quando));
        interno.ingerir(req(p, "C", "299.00", SituacaoTransacao.CAPTURADA, quando));

        // D: situacao diferente
        provedor.ingerir(req(p, "D", "400.00", SituacaoTransacao.CAPTURADA, quando));
        interno.ingerir(req(p, "D", "400.00", SituacaoTransacao.PENDENTE, quando));

        // E: so no interno
        interno.ingerir(req(p, "E", "500.00", SituacaoTransacao.CAPTURADA, quando));

        RespostaConciliacao resposta = conciliacao.conciliar(INICIO, FIM);

        Map<String, TipoDivergencia> porId = resposta.divergencias().stream()
                .filter(d -> d.provedor().equals(p))
                .collect(Collectors.toMap(d -> d.idExterno() + ":" + d.tipo().name(),
                        d -> d.tipo()));

        assertEquals(4, porId.size());
        assertEquals(java.util.Set.of(
                "B:SOMENTE_PROVEDOR",
                "C:VALOR_DIVERGENTE",
                "D:SITUACAO_DIVERGENTE",
                "E:SOMENTE_INTERNO"), porId.keySet());
    }

    private static RequisicaoIngestao req(String provedor, String idExterno, String valor,
                                          SituacaoTransacao situacao, OffsetDateTime quando) {
        return new RequisicaoIngestao(provedor, idExterno, new BigDecimal(valor),
                "BRL", situacao, quando);
    }
}
