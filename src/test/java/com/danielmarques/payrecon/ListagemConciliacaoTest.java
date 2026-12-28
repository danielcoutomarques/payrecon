package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.api.dto.ResumoExecucaoConciliacao;
import com.danielmarques.payrecon.servico.ServicoConciliacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ListagemConciliacaoTest {

    @Autowired
    private ServicoConciliacao conciliacao;

    @Test
    void listaDaMaisRecenteParaAMaisAntigaERespeitaOPagina() {
        // Duas janelas diferentes: a recente precisa vir primeiro na ordem.
        RespostaConciliacao antiga = conciliacao.conciliar(
                OffsetDateTime.parse("2020-01-01T00:00:00-03:00"),
                OffsetDateTime.parse("2020-01-02T00:00:00-03:00"));
        RespostaConciliacao recente = conciliacao.conciliar(
                OffsetDateTime.parse("2026-12-31T00:00:00-03:00"),
                OffsetDateTime.parse("2027-01-01T00:00:00-03:00"));

        Page<ResumoExecucaoConciliacao> primeira = conciliacao.listar(0, 1);

        assertEquals(1, primeira.getSize());
        assertEquals(1, primeira.getContent().size());
        assertTrue(primeira.getTotalElements() >= 2,
                "o banco do teste compartilha execucoes com outras classes");

        ResumoExecucaoConciliacao topo = primeira.getContent().get(0);
        assertTrue(topo.inicioPeriodo().isAfter(antiga.inicioPeriodo()));
        assertTrue(topo.execucaoId().equals(recente.execucaoId())
                        || topo.inicioPeriodo().isAfter(recente.inicioPeriodo()),
                "a execucao mais recente deveria estar no topo");

        Page<ResumoExecucaoConciliacao> segunda = conciliacao.listar(1, 1);
        assertEquals(1, segunda.getContent().size());
        assertFalse(segunda.getContent().get(0).execucaoId().equals(topo.execucaoId()));
    }
}
