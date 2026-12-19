package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.dominio.TransacaoPagamento;
import com.danielmarques.payrecon.repositorio.RepositorioTransacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Regra de ingestao de transacoes.
 *
 * O contrato e simples: ingerir a mesma transacao duas vezes produz uma
 * linha so no banco. O retorno informa se aquela chamada criou algo novo,
 * porque o chamador (webhook, importacao) precisa distinguir os dois casos
 * e o status HTTP depende disso.
 *
 * O insert e o select seguinte rodam na mesma transacao. Se o insert nao
 * gravou por conflito, a leitura traz a linha que ja existia, sem erro para
 * quem chamou.
 */
@Service
public class ServicoIngestao {

    private final RepositorioTransacao repositorio;

    public ServicoIngestao(RepositorioTransacao repositorio) {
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

        TransacaoPagamento transacao = repositorio
                .buscarPorProvedorEIdExterno(requisicao.provedor(), requisicao.idExterno())
                .orElseThrow(() -> new IllegalStateException(
                        "Transacao nao encontrada apos insercao: "
                                + requisicao.provedor() + "/" + requisicao.idExterno()));

        return new ResultadoIngestao(transacao, linhasInseridas == 1);
    }

    @Transactional(readOnly = true)
    public Optional<TransacaoPagamento> buscarPorId(UUID id) {
        return repositorio.findById(id);
    }

    @Transactional(readOnly = true)
    public Page<TransacaoPagamento> listar(Pageable paginacao) {
        return repositorio.findAll(paginacao);
    }

    /** criada indica se esta chamada gravou a transacao ou apenas a reconheceu. */
    public record ResultadoIngestao(TransacaoPagamento transacao, boolean criada) {
    }
}
