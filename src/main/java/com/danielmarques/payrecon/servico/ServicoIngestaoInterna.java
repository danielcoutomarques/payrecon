package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.dominio.TransacaoInterna;
import com.danielmarques.payrecon.repositorio.RepositorioTransacaoInterna;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Ingestao na fonte interna. Mesmo contrato do ServicoIngestao: a
 * idempotencia mora na constraint unica, nao no codigo.
 */
@Service
public class ServicoIngestaoInterna {

    private final RepositorioTransacaoInterna repositorio;

    public ServicoIngestaoInterna(RepositorioTransacaoInterna repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public ResultadoIngestao ingerir(RequisicaoIngestao requisicao) {
        int linhasInseridas = repositorio.inserirSeAusente(
                UUID.randomUUID(),
                requisicao.provedor(),
                requisicao.idExterno(),
                requisicao.valor(),
                requisicao.moeda(),
                requisicao.situacao().name(),
                requisicao.ocorridaEm()
        );

        TransacaoInterna transacao = repositorio
                .buscarPorProvedorEIdExterno(requisicao.provedor(), requisicao.idExterno())
                .orElseThrow(() -> new IllegalStateException(
                        "Transacao interna nao encontrada apos insercao: "
                                + requisicao.provedor() + "/" + requisicao.idExterno()));

        return new ResultadoIngestao(transacao, linhasInseridas == 1);
    }

    public record ResultadoIngestao(TransacaoInterna transacao, boolean criada) {
    }
}
