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

## 9. Importação alimenta a fonte interna com o mesmo padrão de idempotência

**Contexto.** O extrato em CSV é a fonte interna, não uma segunda porta para a tabela do provedor. Gravar no mesmo lugar impediria a conciliação de comparar duas fontes de verdade.

**Decisão.** O importador grava em `transacao_interna`, por `ServicoIngestaoInterna`, que replica o padrão do `RepositorioTransacao`: um insert único com `on conflict (provedor, id_externo) do nothing`, e a constraint única decidindo duplicidade. O importador não tem SQL próprio.

**Consequência.** A garantia continua num lugar só por tabela. Correção de rumo registrada: esta decisão dizia antes que a importação reusava `ServicoIngestao`; passou a valer com a tabela separada. O princípio que permanece é o de não ter regra de duplicidade no importador.

## 10. Linha inválida não derruba o lote

**Contexto.** Extrato de adquirente tem linha torta: vírgula a mais, moeda em minúscula, data sem fuso. Abortar tudo por causa de uma linha obriga quem opera a corrigir o arquivo e reimportar o lote inteiro.

**Decisão.** Cada linha é validada isoladamente. A inválida vira entrada em `erros`, com número da linha e motivo, e as demais seguem. O cabeçalho é a exceção: errado, o arquivo é rejeitado antes de processar qualquer linha, porque sem ele não há como saber o que cada coluna significa.

**Consequência.** A resposta sempre informa o que foi feito: lidas, criadas, repetidas, inválidas e a lista de erros. Reprocessar o mesmo arquivo depois de corrigir é seguro, porque o que já entrou não duplica.

## 11. Fonte interna em tabela separada

**Contexto.** Webhook e extrato chegavam à mesma `transacao_pagamento`, com `unique (provedor, id_externo)`. O mesmo evento pelos dois lados viraria uma linha só, e não haveria "duas fontes" para comparar.

**Alternativa descartada.** Coluna `origem` na tabela existente, com a constraint virando `(provedor, id_externo, origem)`. Funciona, mas mexe na constraint que o projeto inteiro foi construído em cima e invalida o teste de concorrência como prova.

**Decisão.** Tabela `transacao_interna` com as mesmas colunas e a mesma constraint única. O matching compara as duas tabelas pela chave `(provedor, id_externo)`.

**Consequência.** A idempotência do provedor fica intocada. A fonte interna tem idempotência própria, então reimportar o mesmo CSV não duplica.

## 12. Janela obrigatória, com fim exclusivo, sobre ocorridaEm

**Contexto.** Conciliar tudo de uma vez não deixa resultado reproduzível nem comparável com a rodada seguinte.

**Decisão.** Toda conciliação exige `inicioPeriodo` e `fimPeriodo`, filtra as duas fontes por `ocorrida_em >= inicio and < fim` e grava uma linha em `execucao_conciliacao`. A janela usa a data do evento no provedor, nunca `criada_em`, pelo mesmo motivo da decisão sobre as duas colunas de tempo.

**Consequência.** Cada execução tem identidade e pode ser repetida. Fim exclusivo evita sobreposição de janelas adjacentes.

## 13. Uma linha por divergência, separando valor e situação

**Contexto.** Um par pode discordar em valor e em situação ao mesmo tempo. Juntar as duas coisas numa linha só esconderia um dos fatos e complicaria o tratamento.

**Decisão.** `VALOR_DIVERGENTE` e `SITUACAO_DIVERGENTE` são linhas distintas em `divergencia_conciliacao`, cada uma com os valores dos dois lados. `total_divergentes` em `execucao_conciliacao` conta linhas, não pares.

**Consequência.** Quem trata divergência recebe fatos atômicos. O contador pode ser maior que o número de transações divergentes — é INTENCIONAL e deve ser lido assim.

## 14. Relatório agregado conta ocorrências, não transações distintas

**Contexto.** O detalhe de uma execução responde o que divergiu naquela rodada. Somar rodadas levanta outra pergunta — "o que vem divergindo" — e a resposta depende do que se conta.

**Decisão.** `GET /api/v1/divergencias/resumo` agrupa `divergencia_conciliacao` por tipo e por `(provedor, id_externo)`, sem `distinct` em transação. O filtro de período usa `inicio_periodo`/`fim_periodo` de `execucao_conciliacao`, não `ocorrida_em`: a unidade agregada é a execução.

**Consequência.** O total é de ocorrências: a mesma transação que diverge em cinco rodadas conta cinco vezes, e um par com valor e situação diferentes conta duas. É intencional — mede recorrência, não carteira. Quem precisa do número de transações distintas usa o detalhe de cada execução.


## 15. Proxy de /api no nginx, nao no Angular

**Contexto.** Em desenvolvimento o ng serve usa proxy.conf.json. Publicado, o bundle do Angular nao tem proxy; cada chamada a /api sairia para a origem do front.

**Decisao.** O nginx que serve o dist repassa /api/ para api:8080 na rede do compose. O front continua chamando caminhos relativos, sem baseUrl nem CORS no backend.

**Consequencia.** O mesmo codigo funciona em dev (proxy do ng serve) e em producao (proxy do nginx). Se um dia front e API forem para hosts diferentes, o proxy do nginx deixa de valer e entra CORS no cliente.

## 16. Healthcheck nos tres servicos, com dependencia por saude

**Contexto.** depends_on sozinho espera o container existir, nao o servico responder. A API subia antes de o Postgres aceitar conexao, e o web antes de a API escutar.

**Decisao.** Cada servico tem healthcheck proprio: pg_isready no Postgres, curl no /actuator/health da API e wget na raiz do nginx usando 127.0.0.1 (localhost resolvia para IPv6 e o nginx escuta em IPv4). depends_on usa condition: service_healthy. O curl entra na etapa final do Dockerfile da API porque a imagem JRE nao traz cliente HTTP.

**Consequencia.** A ordem de subida e por saude, nao por tempo, e restart: unless-stopped cobre queda do processo. O custo e um apt-get install curl na imagem final e uma chamada HTTP a cada 10s no api.
