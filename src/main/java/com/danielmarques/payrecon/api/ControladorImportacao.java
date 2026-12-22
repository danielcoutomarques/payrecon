package com.danielmarques.payrecon.api;

import com.danielmarques.payrecon.api.dto.ResumoImportacao;
import com.danielmarques.payrecon.servico.ImportadorExtratoCsv;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Importacao de extrato em CSV pelo mesmo caminho idempotente do webhook. */
@RestController
@RequestMapping("/api/v1/transacoes/importacao")
public class ControladorImportacao {

    private final ImportadorExtratoCsv importador;

    public ControladorImportacao(ImportadorExtratoCsv importador) {
        this.importador = importador;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumoImportacao importar(@RequestParam("arquivo") MultipartFile arquivo) {
        try (InputStream entrada = arquivo.getInputStream()) {
            return importador.importar(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo enviado", e);
        }
    }
}
