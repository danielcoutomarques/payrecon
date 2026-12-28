package com.danielmarques.payrecon;

import com.danielmarques.payrecon.api.dto.RequisicaoIngestao;
import com.danielmarques.payrecon.api.dto.RespostaTransacao;
import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.servico.ConsultaTransacaoInterna;
import com.danielmarques.payrecon.servico.ServicoIngestaoInterna;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransacaoInternaConsultaTest {

    @Autowired
    private ServicoIngestaoInterna interno;

    @Autowired
    private ConsultaTransacaoInterna consulta;

    @Test
    void listaOQueFoiGravadoNaFonteInterna() {
        // Provedor unico por execucao para nao colidir com outras classes
        // de teste que compartilham o banco do container.
        String provedor = "interna-" + UUID.randomUUID().toString().substring(0, 6);
        OffsetDateTime quando = OffsetDateTime.parse("2022-05-10T12:00:00-03:00");

        interno.ingerir(req(provedor, "I1", "10.00", quando));
        interno.ingerir(req(provedor, "I2", "20.00", quando));

        Page<RespostaTransacao> pagina = consulta.listar(0, 100);
        List<String> ids = pagina.getContent().stream()
                .filter(t -> t.provedor().equals(provedor))
                .map(RespostaTransacao::idExterno)
                .toList();

        assertTrue(ids.contains("I1") && ids.contains("I2"),
                "os dois ids gravados na fonte interna precisam aparecer na listagem");
    }

    private static RequisicaoIngestao req(String provedor, String idExterno, String valor,
                                          OffsetDateTime quando) {
        return new RequisicaoIngestao(provedor, idExterno, new BigDecimal(valor),
                "BRL", SituacaoTransacao.CAPTURADA, quando);
    }
}
