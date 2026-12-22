package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.servico.CabecalhoInvalidoException;
import com.danielmarques.payrecon.servico.ImportadorExtratoCsv;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/** Importacao de extrato em CSV pelo mesmo caminho idempotente do webhook. */
@RestController
@RequestMapping("/api/v1/transacoes/importacao")
public class ControladorImportacao {

    private final ImportadorExtratoCsv importador;

    public ControladorImportacao(ImportadorExtratoCsv importador) {
        this.importador = importador;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importar(@RequestParam("arquivo") MultipartFile arquivo) {
        if (arquivo.isEmpty()) {
            return problema("arquivo vazio");
        }
        try (InputStream entrada = arquivo.getInputStream()) {
            return ResponseEntity.ok(importador.importar(entrada));
        } catch (CabecalhoInvalidoException e) {
            return problema(e.getMessage());
        } catch (IOException e) {
            return problema("nao foi possivel ler o arquivo");
        }
    }

    private static ResponseEntity<ProblemDetail> problema(String detalhe) {
        ProblemDetail corpo = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
        corpo.setTitle("Requisicao invalida");
        return ResponseEntity.badRequest().body(corpo);
    }
}
