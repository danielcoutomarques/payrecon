package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.ContagemPorTipo;
import com.danielmarques.payrecon.api.dto.DivergenciaPorChave;
import com.danielmarques.payrecon.api.dto.ResumoDivergencias;
import com.danielmarques.payrecon.dominio.TipoDivergencia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Agregacao das divergencias ja gravadas, somando todas as execucoes.
 *
 * O detalhe de uma execucao (GET /api/v1/conciliacoes/{id}) responde "o que
 * divergiu nesta rodada". Esta consulta responde "o que vem divergindo ao
 * longo das rodadas": agrupa divergencia_conciliacao por tipo e por chave.
 *
 * Aviso de leitura: o numero e de OCORRENCIAS, nao de transacoes distintas.
 * A mesma transacao pode divergir em varias execucoes, porque cada rodada
 * grava as suas proprias linhas.
 */
@Service
public class ConsultaDivergencias {

    private final JdbcTemplate jdbc;

    public ConsultaDivergencias(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Resumo opcionalmente limitado as execucoes cuja janela cai dentro de
     * [inicio, fim]. Sem datas, agrega tudo o que existe.
     *
     * O filtro usa inicio_periodo/fim_periodo de execucao_conciliacao, e nao
     * ocorrida_em da transacao, porque a unidade agregada e a execucao:
     * "as rodadas que rodaram em dezembro", nao "as transacoes de dezembro".
     */
    @Transactional(readOnly = true)
    public ResumoDivergencias resumo(OffsetDateTime inicio, OffsetDateTime fim) {
        boolean filtrado = inicio != null && fim != null;

        // Juncao e predicado montados uma vez e reaproveitados nas tres
        // consultas, para que as tres usem exatamente o mesmo filtro.
        String juncao = filtrado
                ? " join execucao_conciliacao e on e.id = d.execucao_id"
                  + " where e.inicio_periodo >= ? and e.fim_periodo <= ?"
                : "";
        Object[] parametros = filtrado ? new Object[]{inicio, fim} : new Object[]{};

        Long total = jdbc.queryForObject(
                "select count(*) from divergencia_conciliacao d" + juncao,
                Long.class, parametros);

        Long execucoes = jdbc.queryForObject(
                "select count(distinct d.execucao_id) from divergencia_conciliacao d" + juncao,
                Long.class, parametros);

        List<ContagemPorTipo> porTipo = jdbc.query(
                "select d.tipo, count(*) as ocorrencias"
                        + " from divergencia_conciliacao d" + juncao
                        + " group by d.tipo"
                        + " order by ocorrencias desc, d.tipo",
                (rs, linha) -> new ContagemPorTipo(
                        TipoDivergencia.valueOf(rs.getString("tipo")),
                        rs.getLong("ocorrencias")),
                parametros);

        // Cinco chaves que mais aparecem: o bastante para apontar o problema
        // recorrente sem virar uma listagem completa (que ja existe no detalhe).
        List<DivergenciaPorChave> maisFrequentes = jdbc.query(
                "select d.provedor, d.id_externo, count(*) as ocorrencias"
                        + " from divergencia_conciliacao d" + juncao
                        + " group by d.provedor, d.id_externo"
                        + " order by ocorrencias desc, d.provedor, d.id_externo"
                        + " limit 5",
                (rs, linha) -> new DivergenciaPorChave(
                        rs.getString("provedor"),
                        rs.getString("id_externo"),
                        rs.getLong("ocorrencias")),
                parametros);

        return new ResumoDivergencias(
                total == null ? 0 : total,
                execucoes == null ? 0 : execucoes,
                porTipo,
                maisFrequentes);
    }
}
