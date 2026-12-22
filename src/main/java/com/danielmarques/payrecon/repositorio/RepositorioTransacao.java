package com.danielmarques.payrecon.repositorio;

import com.danielmarques.payrecon.dominio.TransacaoPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Acesso as transacoes.
 *
 * O metodo inserirSeAusente existe para resolver concorrencia de forma
 * correta. Buscar antes de inserir parece suficiente, mas duas threads
 * podem consultar ao mesmo tempo, ambas nao encontrar nada e tentar gravar.
 * Uma delas falha com violacao de constraint em producao, sob carga.
 *
 * Aqui o insert e unico e a decisao fica no banco: ON CONFLICT DO NOTHING
 * devolve 0 linhas quando o par (provedor, id_externo) ja existe. Zero
 * significa "evento repetido", um significa "transacao nova".
 */
public interface RepositorioTransacao extends JpaRepository<TransacaoPagamento, UUID> {

    /*
     * A consulta esta escrita a mao porque "buscarPor" nao e um prefixo que
     * o Spring Data reconheca (ele espera find, read, get, query, search ou
     * stream). Sem o @Query o framework tentaria ler o nome do metodo como
     * nome de propriedade e falharia na inicializacao. O nome em portugues
     * vale mais que a consulta derivada aqui, entao a consulta e explicita.
     */
    @Query("""
            select t from TransacaoPagamento t
             where t.provedor = :provedor
               and t.idExterno = :idExterno
            """)
    Optional<TransacaoPagamento> buscarPorProvedorEIdExterno(
            @Param("provedor") String provedor,
            @Param("idExterno") String idExterno);

    @Modifying
    @Query(value = """
            insert into transacao_pagamento
                (id, provedor, id_externo, valor, moeda, situacao, ocorrida_em)
            values
                (:id, :provedor, :idExterno, :valor, :moeda, :situacao, :ocorridaEm)
            on conflict (provedor, id_externo) do nothing
            """, nativeQuery = true)
    int inserirSeAusente(@Param("id") UUID id,
                         @Param("provedor") String provedor,
                         @Param("idExterno") String idExterno,
                         @Param("valor") BigDecimal valor,
                         @Param("moeda") String moeda,
                         @Param("situacao") String situacao,
                         @Param("ocorridaEm") OffsetDateTime ocorridaEm);
    @Query("""
            select t from TransacaoPagamento t
             where t.ocorridaEm >= :inicio
               and t.ocorridaEm < :fim
            """)
    List<TransacaoPagamento> buscarNaJanela(@Param("inicio") OffsetDateTime inicio,
                                            @Param("fim") OffsetDateTime fim);
}
