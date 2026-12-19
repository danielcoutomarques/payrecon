# Registro de decisões

Cada entrada traz o contexto, a decisão e a consequência. O objetivo é que quem ler entenda por que o código está assim, e não apenas como ele está.

## 1. Idempotência garantida pelo banco

**Contexto.** Webhook reenviado e retry de rede produzem requisições repetidas com o mesmo identificador do provedor. Duplicar transação invalida qualquer conciliação posterior.

**Alternativa descartada.** Consultar o banco antes de inserir. Parece resolver e funciona em teste manual, mas duas requisições simultâneas com o mesmo `id_externo` passam as duas pela consulta vazia antes de qualquer escrita, e a segunda falha com violação de constraint em produção, sob carga.

**Decisão.** O insert é uma instrução única com `on conflict (provedor, id_externo) do nothing`, apoiado na constraint única da tabela. O retorno do driver diz se houve linha gravada.

**Consequência.** A garantia vale mesmo com múltiplas instâncias da aplicação e não depende de coordenação entre threads. O custo é que a lógica de duplicidade fica no SQL, não no Java, e quem mexer na migration precisa entender a constraint como parte do contrato.

## 2. `ddl-auto: validate` com schema versionado no Flyway

**Contexto.** O Hibernate consegue criar e alterar tabelas sozinho, o que é conveniente em desenvolvimento e perigoso em qualquer outro ambiente.

**Decisão.** O schema é escrito em SQL versionado. O Hibernate apenas verifica se as entidades batem com o banco na inicialização.

**Consequência.** Divergência entre entidade e tabela falha na subida, não meses depois em produção. Em troca, toda alteração de modelo exige migration, e o alinhamento entre nome de coluna e mapeamento precisa ser explícito.

## 3. `timestamptz` em vez de `timestamp`

**Contexto.** Conciliação compara janelas de tempo entre sistemas que operam em fusos diferentes.

**Decisão.** Todas as colunas de tempo usam `timestamptz`, e o código usa `OffsetDateTime`.

**Consequência.** A comparação é correta independentemente do fuso do servidor. A leitura direta da tabela mostra o instante em UTC, o que exige atenção de quem consulta manualmente.

## 4. Duas colunas de tempo na transação

**Contexto.** Existe o instante em que a transação aconteceu no provedor e o instante em que o nosso sistema gravou.

**Decisão.** `ocorrida_em` guarda o tempo do provedor, `criada_em` o nosso. A janela de conciliação usa sempre `ocorrida_em`.

**Consequência.** Um webhook atrasado entra no período correto. A alternativa, usar apenas o nosso carimbo, jogaria a transação para o dia do reenvio e criaria divergência fantasma.

## 5. Português no domínio, inglês na tecnologia

**Decisão.** Nomes de classe, tabela, coluna, método de negócio, rota e campo JSON ficam em português. Nomes de tecnologia (`JpaRepository`, `Page`, `@Entity`, verbo HTTP) ficam como são.

**Consequência.** O código lê como o domínio, sem tradução mental. Consultas derivadas do Spring Data não aceitam prefixo em português, então métodos que precisam de nome próprio recebem `@Query` explícita. Foi o que aconteceu com `buscarPorProvedorEIdExterno`.

## 6. `ProblemDetail` nos erros de validação

**Decisão.** Erro de requisição devolve `application/problem+json` no formato da RFC 9457, com a lista de campos inválidos no detalhe.

**Consequência.** O cliente sabe exatamente o que corrigir sem ler log. As mensagens do validador saem em inglês por padrão, pendência conhecida e anotada no roteiro.

## 7. Porta 5433 no host

**Decisão.** O Postgres do compose publica 5433 para fora e mantém 5432 dentro da rede do container.

**Consequência.** Não conflita com uma instalação local do Postgres na porta padrão, situação comum em máquina de desenvolvimento.

## 8. Teste de concorrência em vez de confiança na revisão

**Contexto.** A idempotência foi verificada com duas requisições manuais em sequência. Esse cenário não prova nada sobre o caso real, porque a segunda requisição encontra a primeira já commitada e nunca disputa a constraint.

**Decisão.** Um teste com 8 threads disparadas pelo mesmo `CountDownLatch`, repetido 20 vezes com identificadores diferentes, conferindo que exatamente uma chamada cria, que todos os ids coincidem e que o banco mantém uma linha.

**Consequência.** A garantia fica verificada por build, não por inspeção. O teste roda contra um Postgres efêmero na imagem `postgres:16-alpine`, fixa de propósito, para não mudar de comportamento quando a tag `latest` avançar. Não cobre múltiplas JVMs, mas a decisão sobre duplicidade está na constraint do banco sob `READ_COMMITTED`, que é o mesmo mecanismo para qualquer número de instâncias.
