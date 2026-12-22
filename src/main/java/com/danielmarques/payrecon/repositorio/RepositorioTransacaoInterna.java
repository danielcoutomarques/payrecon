package com.danielmarques.payrecon.repositorio;

import com.danielmarques.payrecon.dominio.TransacaoInterna;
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
 * Acesso a fonte interna. Mesmo contrato do RepositorioTransacao: o insert
 * e unico e a decisao sobre duplicidade fica no banco via ON CONFLICT.
 */
public interface RepositorioTransacaoInterna extends JpaRepository<TransacaoInterna, UUID> {

    @Query("""
            select t from TransacaoInterna t
             where t.provedor = :provedor
               and t.idExterno = :idExterno
            """)
    Optional<TransacaoInterna> buscarPorProvedorEIdExterno(
            @Param("provedor") String provedor,
            @Param("idExterno") String idExterno);

    @Query("""
            select t from TransacaoInterna t
             where t.ocorridaEm >= :inicio
               and t.ocorridaEm < :fim
            """)
    List<TransacaoInterna> buscarNaJanela(@Param("inicio") OffsetDateTime inicio,
                                          @Param("fim") OffsetDateTime fim);

    @Modifying
    @Query(value = """
            insert into transacao_interna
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
}
