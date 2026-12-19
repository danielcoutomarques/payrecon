package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.RespostaTransacao;
import com.danielmarques.payrecon.servico.ServicoIngestao;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

/**
 * Endpoints de transacao.
 *
 * O POST responde 201 quando cria e 200 quando a transacao ja existia. A
 * diferenca nao e cosmetico: quem integra precisa saber se houve escrita
 * para decidir se segue o fluxo ou se apenas confirma o recebimento.
 *
 * O cabecalho Location no 201 aponta para o recurso criado, o que permite
 * ao cliente buscar a transacao sem montar a URL na mao.
 */
@RestController
@RequestMapping("/api/v1/transacoes")
public class ControladorTransacao {

    private final ServicoIngestao servico;

    public ControladorTransacao(ServicoIngestao servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<RespostaTransacao> ingerir(@Valid @RequestBody RequisicaoIngestao requisicao) {
        ServicoIngestao.ResultadoIngestao resultado = servico.ingerir(requisicao);
        RespostaTransacao corpo = RespostaTransacao.de(resultado.transacao());

        if (!resultado.criada()) {
            return ResponseEntity.ok(corpo);
        }

        var localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(corpo.id())
                .toUri();

        return ResponseEntity.created(localizacao).body(corpo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespostaTransacao> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.of(servico.buscarPorId(id).map(RespostaTransacao::de));
    }

    @GetMapping
    public Page<RespostaTransacao> listar(@RequestParam(defaultValue = "0") int pagina,
                                          @RequestParam(defaultValue = "20") int tamanho) {
        return servico.listar(PageRequest.of(pagina, Math.min(tamanho, 100)))
                .map(RespostaTransacao::de);
    }
}
