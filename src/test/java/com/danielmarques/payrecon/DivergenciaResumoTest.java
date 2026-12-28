package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.ContagemPorTipo;
import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.ResumoDivergencias;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.dominio.TipoDivergencia;
import com.danielmarques.payrecon.servico.ConsultaDivergencias;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import com.danielmarques.payrecon.servico.ServicoIngestao;
import com.danielmarques.payrecon.servico.ServicoIngestaoInterna;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DivergenciaResumoTest {

    // Janela em 2022 para nao se misturar com as datas usadas nas outras classes.
    private static final OffsetDateTime INICIO = OffsetDateTime.parse("2022-07-01T00:00:00-03:00");
    private static final OffsetDateTime FIM = OffsetDateTime.parse("2022-07-02T00:00:00-03:00");
    private static final OffsetDateTime QUANDO = OffsetDateTime.parse("2022-07-01T12:00:00-03:00");

    @Autowired
    private ServicoIngestao provedor;

    @Autowired
    private ServicoIngestaoInterna interno;

    @Autowired
    private ServicoConciliacao conciliacao;

    @Autowired
    private ConsultaDivergencias consulta;

    @Test
    void somaAsOcorrenciasDoTipoValorDivergente() {
        // O container e compartilhado com as outras classes de teste, entao o
        // provedor leva um sufixo aleatorio e as assercoes usam ">=".
        String p = "resumo-" + UUID.randomUUID().toString().substring(0, 6);

        provedor.ingerir(req(p, "R1", "100.00"));
        interno.ingerir(req(p, "R1", "90.00"));

        conciliacao.conciliar(INICIO, FIM);

        ResumoDivergencias r = consulta.resumo(null, null);

        assertTrue(r.totalOcorrencias() >= 1);
        assertTrue(r.totalExecucoes() >= 1);

        long valorDivergente = r.porTipo().stream()
                .filter(c -> c.tipo() == TipoDivergencia.VALOR_DIVERGENTE)
                .mapToLong(ContagemPorTipo::ocorrencias)
                .sum();
        assertTrue(valorDivergente >= 1,
                "a divergencia de valor gravada pela execucao precisa aparecer no resumo");
    }

    @Test
    void janelaSemExecucaoDevolveZero() {
        // Nenhuma execucao roda em 1999: o filtro por janela tem que zerar tudo.
        ResumoDivergencias r = consulta.resumo(
                OffsetDateTime.parse("1999-01-01T00:00:00-03:00"),
                OffsetDateTime.parse("1999-01-02T00:00:00-03:00"));

        assertEquals(0, r.totalOcorrencias());
        assertEquals(0, r.totalExecucoes());
        assertTrue(r.porTipo().isEmpty());
    }

    private static RequisicaoIngestao req(String provedor, String idExterno, String valor) {
        return new RequisicaoIngestao(provedor, idExterno, new BigDecimal(valor),
                "BRL", SituacaoTransacao.CAPTURADA, QUANDO);
    }
}
