package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.DivergenciaResumo;
import com.danielmarques.payrecon.api.dto.RespostaConciliacao;
import com.danielmarques.payrecon.api.dto.ResumoExecucaoConciliacao;
import com.danielmarques.payrecon.dominio.TipoDivergencia;
import com.danielmarques.payrecon.dominio.TransacaoInterna;
import com.danielmarques.payrecon.dominio.TransacaoPagamento;
import com.danielmarques.payrecon.repositorio.RepositorioTransacao;
import com.danielmarques.payrecon.repositorio.RepositorioTransacaoInterna;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Compara as duas fontes dentro de uma janela e grava o resultado.
 *
 * A janela usa ocorridaEm, nunca criadaEm: a data que vale e a do evento no
 * provedor, para que webhook atrasado nao caia no periodo errado. O fim e
 * exclusivo, [inicio, fim).
 *
 * Uma linha por divergencia. Um par com valor e situacao diferentes gera
 * duas linhas, porque sao dois fatos distintos para quem for tratar.
 */
@Service
public class ServicoConciliacao {

    private static final String SITUACAO_CONCLUIDA = "CONCLUIDA";

    private final RepositorioTransacao repositorioProvedor;
    private final RepositorioTransacaoInterna repositorioInterno;
    private final JdbcTemplate jdbc;

    public ServicoConciliacao(RepositorioTransacao repositorioProvedor,
                              RepositorioTransacaoInterna repositorioInterno,
                              JdbcTemplate jdbc) {
        this.repositorioProvedor = repositorioProvedor;
        this.repositorioInterno = repositorioInterno;
        this.jdbc = jdbc;
    }

    @Transactional
    public RespostaConciliacao conciliar(OffsetDateTime inicio, OffsetDateTime fim) {
        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException("fimPeriodo deve ser posterior a inicioPeriodo");
        }

        Map<String, TransacaoPagamento> provedor = indexar(
                repositorioProvedor.buscarNaJanela(inicio, fim),
                TransacaoPagamento::getProvedor, TransacaoPagamento::getIdExterno);
        Map<String, TransacaoInterna> interno = indexar(
                repositorioInterno.buscarNaJanela(inicio, fim),
                TransacaoInterna::getProvedor, TransacaoInterna::getIdExterno);

        List<DivergenciaResumo> divergencias = new ArrayList<>();
        int conciliadas = 0;

        for (Map.Entry<String, TransacaoPagamento> entrada : provedor.entrySet()) {
            TransacaoPagamento p = entrada.getValue();
            TransacaoInterna i = interno.get(entrada.getKey());

            if (i == null) {
                divergencias.add(new DivergenciaResumo(TipoDivergencia.SOMENTE_PROVEDOR,
                        p.getProvedor(), p.getIdExterno(),
                        p.getValor(), null, p.getSituacao().name(), null));
                continue;
            }

            boolean valorDiferente = p.getValor().compareTo(i.getValor()) != 0;
            boolean situacaoDiferente = p.getSituacao() != i.getSituacao();

            if (!valorDiferente && !situacaoDiferente) {
                conciliadas++;
                continue;
            }
            if (valorDiferente) {
                divergencias.add(new DivergenciaResumo(TipoDivergencia.VALOR_DIVERGENTE,
                        p.getProvedor(), p.getIdExterno(),
                        p.getValor(), i.getValor(),
                        p.getSituacao().name(), i.getSituacao().name()));
            }
            if (situacaoDiferente) {
                divergencias.add(new DivergenciaResumo(TipoDivergencia.SITUACAO_DIVERGENTE,
                        p.getProvedor(), p.getIdExterno(),
                        p.getValor(), i.getValor(),
                        p.getSituacao().name(), i.getSituacao().name()));
            }
        }

        for (Map.Entry<String, TransacaoInterna> entrada : interno.entrySet()) {
            if (!provedor.containsKey(entrada.getKey())) {
                TransacaoInterna i = entrada.getValue();
                divergencias.add(new DivergenciaResumo(TipoDivergencia.SOMENTE_INTERNO,
                        i.getProvedor(), i.getIdExterno(),
                        null, i.getValor(), null, i.getSituacao().name()));
            }
        }

        UUID execucaoId = UUID.randomUUID();
        jdbc.update("""
                insert into execucao_conciliacao
                    (id, inicio_periodo, fim_periodo, situacao, total_conciliadas, total_divergentes)
                values (?, ?, ?, ?, ?, ?)
                """, execucaoId, inicio, fim, SITUACAO_CONCLUIDA, conciliadas, divergencias.size());

        for (DivergenciaResumo d : divergencias) {
            jdbc.update("""
                    insert into divergencia_conciliacao
                        (id, execucao_id, tipo, provedor, id_externo,
                         valor_provedor, valor_interno, situacao_provedor, situacao_interno)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), execucaoId, d.tipo().name(), d.provedor(), d.idExterno(),
                    d.valorProvedor(), d.valorInterno(), d.situacaoProvedor(), d.situacaoInterno());
        }

        return new RespostaConciliacao(execucaoId, inicio, fim,
                conciliadas, divergencias.size(), divergencias);
    }

    @Transactional(readOnly = true)
    public Optional<RespostaConciliacao> buscar(UUID execucaoId) {
        List<RespostaConciliacao> execucoes = jdbc.query("""
                select id, inicio_periodo, fim_periodo, total_conciliadas, total_divergentes
                  from execucao_conciliacao
                 where id = ?
                """, (rs, linha) -> new RespostaConciliacao(
                        rs.getObject("id", UUID.class),
                        rs.getObject("inicio_periodo", OffsetDateTime.class),
                        rs.getObject("fim_periodo", OffsetDateTime.class),
                        rs.getInt("total_conciliadas"),
                        rs.getInt("total_divergentes"),
                        List.of()),
                execucaoId);

        if (execucoes.isEmpty()) {
            return Optional.empty();
        }

        List<DivergenciaResumo> divergencias = jdbc.query("""
                select tipo, provedor, id_externo,
                       valor_provedor, valor_interno,
                       situacao_provedor, situacao_interno
                  from divergencia_conciliacao
                 where execucao_id = ?
                 order by tipo, provedor, id_externo
                """, (rs, linha) -> new DivergenciaResumo(
                        TipoDivergencia.valueOf(rs.getString("tipo")),
                        rs.getString("provedor"),
                        rs.getString("id_externo"),
                        rs.getBigDecimal("valor_provedor"),
                        rs.getBigDecimal("valor_interno"),
                        rs.getString("situacao_provedor"),
                        rs.getString("situacao_interno")),
                execucaoId);

        RespostaConciliacao execucao = execucoes.get(0);
        return Optional.of(new RespostaConciliacao(
                execucao.execucaoId(),
                execucao.inicioPeriodo(),
                execucao.fimPeriodo(),
                execucao.totalConciliadas(),
                execucao.totalDivergentes(),
                divergencias));
    }

    /**
     * Lista as execucoes gravadas, da mais recente para a mais antiga.
     *
     * O limite por pagina e repetido aqui, e nao so no controlador, porque
     * este metodo tambem pode ser chamado de outro lugar no futuro e um
     * tamanho de pagina aberto derruba o banco sem querer.
     */
    @Transactional(readOnly = true)
    public Page<ResumoExecucaoConciliacao> listar(int pagina, int tamanho) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), 100);

        Long total = jdbc.queryForObject(
                "select count(*) from execucao_conciliacao", Long.class);

        List<ResumoExecucaoConciliacao> itens = jdbc.query("""
                select id, inicio_periodo, fim_periodo, total_conciliadas, total_divergentes
                  from execucao_conciliacao
                 order by inicio_periodo desc, id
                 limit ? offset ?
                """, (rs, linha) -> new ResumoExecucaoConciliacao(
                        rs.getObject("id", UUID.class),
                        rs.getObject("inicio_periodo", OffsetDateTime.class),
                        rs.getObject("fim_periodo", OffsetDateTime.class),
                        rs.getInt("total_conciliadas"),
                        rs.getInt("total_divergentes")),
                tamanhoSeguro, (long) paginaSegura * tamanhoSeguro);

        return new PageImpl<>(itens, PageRequest.of(paginaSegura, tamanhoSeguro),
                total == null ? 0 : total);
    }

    private static String chave(String provedor, String idExterno) {
        return provedor + "\u0000" + idExterno;
    }

    private static <T> Map<String, T> indexar(List<T> linhas,
                                              java.util.function.Function<T, String> provedor,
                                              java.util.function.Function<T, String> idExterno) {
        Map<String, T> mapa = new HashMap<>();
        for (T linha : linhas) {
            mapa.putIfAbsent(chave(provedor.apply(linha), idExterno.apply(linha)), linha);
        }
        return mapa;
    }
}
