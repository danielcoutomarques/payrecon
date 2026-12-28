package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.RespostaTransacao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Leitura paginada da fonte interna (tabela transacao_interna).
 *
 * A importacao grava na fonte interna e a conciliacao compara as duas
 * fontes, mas ate agora nada lia essas linhas. Esta consulta fecha a
 * lacuna com SQL direto, no mesmo padrao de ServicoConciliacao: sem
 * entidade gerenciada, sem lazy, so o select que a tela precisa.
 */
@Service
public class ConsultaTransacaoInterna {

    private final JdbcTemplate jdbc;

    public ConsultaTransacaoInterna(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Lista a fonte interna da mais recente para a mais antiga.
     *
     * A ordenacao usa ocorrida_em (data do evento) e desempata por id, para
     * que duas linhas com o mesmo instante aparecam sempre na mesma ordem
     * entre paginas. O limite de 100 e repetido aqui, nao so no controlador.
     */
    @Transactional(readOnly = true)
    public Page<RespostaTransacao> listar(int pagina, int tamanho) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), 100);

        Long total = jdbc.queryForObject(
                "select count(*) from transacao_interna", Long.class);

        List<RespostaTransacao> itens = jdbc.query("""
                select id, provedor, id_externo, valor, moeda, situacao,
                       ocorrida_em, criada_em
                  from transacao_interna
                 order by ocorrida_em desc, id
                 limit ? offset ?
                """, (rs, linha) -> new RespostaTransacao(
                        rs.getObject("id", UUID.class),
                        rs.getString("provedor"),
                        rs.getString("id_externo"),
                        rs.getBigDecimal("valor"),
                        rs.getString("moeda"),
                        SituacaoTransacao.valueOf(rs.getString("situacao")),
                        rs.getObject("ocorrida_em", OffsetDateTime.class),
                        rs.getObject("criada_em", OffsetDateTime.class)),
                tamanhoSeguro, (long) paginaSegura * tamanhoSeguro);

        return new PageImpl<>(itens, PageRequest.of(paginaSegura, tamanhoSeguro),
                total == null ? 0 : total);
    }
}
