package com.danielmarques.payrecon.servico;

import com.danielmarques.payrecon.api.dto.ErroImportacao;
import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.ResumoImportacao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Leitura de extrato em CSV e ingestao pelo mesmo caminho do webhook.
 *
 * Nao existe regra de duplicidade aqui. Cada linha valida chama
 * ServicoIngestao.ingerir, que decide no banco via ON CONFLICT. Linha
 * repetida dentro do proprio arquivo cai no mesmo caminho, porque a
 * segunda chamada encontra a linha gravada pela primeira.
 *
 * Linha invalida nao derruba o lote: entra na lista de erros com o numero
 * da linha e o motivo, e as demais seguem. O formato usa virgula como
 * separador e nao suporta campo entre aspas.
 */
@Service
public class ImportadorExtratoCsv {

    private static final String CABECALHO = "provedor,idExterno,valor,moeda,situacao,ocorridaEm";
    private static final int COLUNAS = 6;

    private final ServicoIngestaoInterna servicoIngestao;
    private final Validator validador;

    public ImportadorExtratoCsv(ServicoIngestaoInterna servicoIngestao, Validator validador) {
        this.servicoIngestao = servicoIngestao;
        this.validador = validador;
    }

    public ResumoImportacao importar(InputStream entrada) {
        List<String> linhas = ler(entrada);

        int inicio = 0;
        while (inicio < linhas.size() && linhas.get(inicio).isBlank()) {
            inicio++;
        }
        if (inicio == linhas.size()) {
            throw new CabecalhoInvalidoException("arquivo sem cabecalho");
        }
        String cabecalho = linhas.get(inicio).replace("\uFEFF", "").trim();
        if (!cabecalho.equalsIgnoreCase(CABECALHO)) {
            throw new CabecalhoInvalidoException("cabecalho deve ser: " + CABECALHO);
        }

        int lidas = 0;
        int criadas = 0;
        int repetidas = 0;
        int invalidas = 0;
        List<ErroImportacao> erros = new ArrayList<>();

        for (int i = inicio + 1; i < linhas.size(); i++) {
            String conteudo = linhas.get(i).trim();
            if (conteudo.isEmpty()) {
                continue;
            }
            int numeroLinha = i + 1;
            lidas++;

            String[] campos = conteudo.split(",", -1);
            if (campos.length != COLUNAS) {
                erros.add(new ErroImportacao(numeroLinha,
                        "esperava " + COLUNAS + " colunas, encontrou " + campos.length));
                invalidas++;
                continue;
            }

            RequisicaoIngestao requisicao;
            try {
                requisicao = new RequisicaoIngestao(
                        campos[0].trim(),
                        campos[1].trim(),
                        new BigDecimal(campos[2].trim()),
                        campos[3].trim(),
                        SituacaoTransacao.valueOf(campos[4].trim().toUpperCase()),
                        OffsetDateTime.parse(campos[5].trim()));
            } catch (RuntimeException e) {
                erros.add(new ErroImportacao(numeroLinha, "valor invalido: " + e.getMessage()));
                invalidas++;
                continue;
            }

            Set<ConstraintViolation<RequisicaoIngestao>> violacoes = validador.validate(requisicao);
            if (!violacoes.isEmpty()) {
                String motivo = violacoes.stream()
                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                erros.add(new ErroImportacao(numeroLinha, motivo));
                invalidas++;
                continue;
            }

            try {
                if (servicoIngestao.ingerir(requisicao).criada()) {
                    criadas++;
                } else {
                    repetidas++;
                }
            } catch (RuntimeException e) {
                erros.add(new ErroImportacao(numeroLinha, "falha ao gravar: " + e.getMessage()));
                invalidas++;
            }
        }

        return new ResumoImportacao(lidas, criadas, repetidas, invalidas, erros);
    }

    private static List<String> ler(InputStream entrada) {
        try {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo", e);
        }
    }
}
