package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.ResumoImportacao;
import com.danielmarques.payrecon.servico.ImportadorExtratoCsv;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ImportacaoCsvTest {

    @Autowired
    private ImportadorExtratoCsv importador;

    private final String sufixo = UUID.randomUUID().toString().substring(0, 8);

    @Test
    void loteComLinhaRepetidaEInvalidaIngereSoAsValidas() {
        ResumoImportacao primeiro = importar();

        assertEquals(4, primeiro.linhasLidas());
        assertEquals(1, primeiro.criadas());
        assertEquals(1, primeiro.repetidas());
        assertEquals(2, primeiro.invalidas());
        assertEquals(4, primeiro.erros().get(0).linha());
        assertEquals(5, primeiro.erros().get(1).linha());

        ResumoImportacao segundo = importar();

        assertEquals(0, segundo.criadas());
        assertEquals(2, segundo.repetidas());
    }

    private ResumoImportacao importar() {
        String csv = """
                provedor,idExterno,valor,moeda,situacao,ocorridaEm
                stripe,csv_%s,150.00,BRL,CAPTURADA,2026-12-19T10:00:00-03:00
                stripe,csv_%s,150.00,BRL,CAPTURADA,2026-12-19T10:00:00-03:00
                stripe,csv_%s_b,50.00,brl,CAPTURADA,2026-12-19T11:00:00-03:00
                stripe,csv_%s_c
                """.formatted(sufixo, sufixo, sufixo, sufixo);
        return importador.importar(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
    }
}
