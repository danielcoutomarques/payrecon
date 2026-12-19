package com.danielmarques.payrecon;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/*
 * Banco efemero para os testes. A imagem e fixa de proposito: usar "latest"
 * faz o teste rodar contra uma versao diferente da do compose assim que a
 * tag muda, e a falha aparece sem nenhuma alteracao no nosso codigo.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"));
    }
}
