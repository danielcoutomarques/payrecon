# Glossário

**Transação.** Um evento financeiro reportado por um provedor de pagamento. No código, `TransacaoPagamento` e a tabela `transacao_pagamento`.

**Provedor.** A empresa que processa o pagamento e reporta o evento. Exemplos: `stripe`, `pagarme`, `mercadopago`. Guardado como texto de até 40 caracteres.

**id_externo.** O identificador da transação no provedor. Junto com `provedor` forma a chave que impede duplicidade. É o campo que o webhook reenvia igual todas as vezes, e por isso é a base da idempotência.

**Situação.** Estágio da transação no provedor: `PENDENTE`, `AUTORIZADA`, `CAPTURADA`, `ESTORNADA`, `RECUSADA`. Gravada como texto para que a leitura direta da tabela seja legível e para que reordenar o enum no código não corrompa dados existentes.

**Captura.** Ato de efetivar o valor autorizado. Uma transação autorizada pode nunca ser capturada.

**Estorno.** Devolução do valor ao pagador. Gera um evento novo, não apaga o anterior.

**Idempotência.** Propriedade de uma operação que pode ser executada várias vezes com o mesmo efeito de uma única execução. Aqui, ingerir o mesmo evento duas vezes produz uma linha.

**Conciliação.** Comparação entre duas fontes de dados sobre o mesmo conjunto de transações, com o objetivo de encontrar o que diverge.

**Divergência.** Qualquer diferença encontrada na conciliação: transação que existe em uma fonte e não na outra, ou a mesma transação com valor ou situação diferente.

**Janela de conciliação.** Período comparado em uma execução, definido por `inicio_periodo` e `fim_periodo` em `execucao_conciliacao`.

**Execução de conciliação.** Uma rodada de comparação registrada em `execucao_conciliacao`, com os totais de transações conciliadas e divergentes. Existe no schema, ainda sem código.

**Matching.** O emparelhamento entre uma transação da fonte interna e uma do provedor, usando o par `(provedor, id_externo)` como chave de busca.

**Webhook.** Requisição HTTP que o provedor envia quando algo muda. É a origem da duplicidade quando a entrega se repete.

**Fonte interna.** O que o sistema interno registra sobre as mesmas transações. No código, `TransacaoInterna` e a tabela `transacao_interna`, separada de `transacao_pagamento` para que a conciliação compare duas fontes de verdade.

**Execução de conciliação.** Uma rodada de comparação, identificada por `execucao_id`, com período e contadores. Gravada em `execucao_conciliacao`.

**Tipos de divergência.** `SOMENTE_PROVEDOR` e `SOMENTE_INTERNO` (existe em um lado e não no outro), `VALOR_DIVERGENTE` e `SITUACAO_DIVERGENTE` (existe nos dois, com valor ou situação diferente). Um par pode gerar duas linhas.

