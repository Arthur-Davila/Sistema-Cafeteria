# Roteiro de apresentação em vídeo — Sistema Cafeteria

Este roteiro foi preparado para a interface e as evidências atualmente documentadas no repositório. A atividade compartilhada pede um link para o vídeo, mas não informa duração nem uma lista de funcionalidades obrigatórias. A duração abaixo é apenas uma sugestão: aproximadamente 7 a 9 minutos.

> **Importante:** não apresente como concluído um fluxo que não tenha ensaiado. A última validação E2E registrou um bloqueio no fluxo de pedidos: os produtos do cardápio não estão associados a setores de produção. Pagamento e acompanhamento não foram validados nesse fluxo.

## Antes de gravar

1. Confirme com o professor se a entrega tardia será aceita.
2. Use um ambiente de demonstração e dados fictícios. Não mostre dados pessoais, senhas, tokens ou informações reais de clientes.
3. Abra a aplicação em `http://localhost:8080/` e deixe as telas necessárias preparadas:
   - Pedidos e estoque: `/`
   - Login e gestão: `/gestao/login.html`
   - Fornecedores: `/gestao/fornecedores.html`
   - Compras: `/gestao/compras.html`
4. Faça um ensaio sem gravar. Confirme que a tela abre, os dados aparecem e as ações que pretende demonstrar funcionam.
5. Se o login de demonstração não estiver funcionando, não mostre a senha nem improvise: explique a funcionalidade e passe para outra tela.
6. **Não demonstre um pagamento como concluído** enquanto a inclusão de um produto no pedido não tiver sido corrigida e testada. O ambiente atual apresenta HTTP 422 por falta de associação produto–setor.
7. Feche abas e notificações que não serão usadas. Grave a tela inteira, com zoom confortável e cursor visível.

## Roteiro para ler durante a gravação

### 1. Abertura — 0:00 a 0:50

**Mostrar:** página inicial do sistema.

**Falar:**

> “Olá, professor. Este é o Sistema Cafeteria, desenvolvido para apoiar a operação de uma cafeteria. Conforme o Apêndice B, a cota da equipe totaliza seis funcionalidades de alta complexidade, três médias e seis baixas: três integrantes fizeram duas altas cada, e três fizeram uma média e duas baixas cada.”

> “Na branch que estamos apresentando, há implementação identificada para F01, F02, F03, F04, F06, F10, F12, F14, F15, F16 e F19. Como funcionalidades complementares, parciais ou sem evidência de fluxo completo, temos F05, F07, F08, F09, F11, F13, F17 e F18. Essa classificação é baseada no código atual; a distribuição individual das cotas deve ser confirmada com a equipe.”

> “Vou mostrar os fluxos que conseguimos validar e indicar com transparência o que ainda precisa de integração ou validação.”

**Nota para a equipe:** se a matriz oficial de funcionalidades por integrante diferir dessa classificação baseada nas evidências da branch, substitua as listas antes da gravação.

### 2. Organização do sistema — 0:50 a 1:30

**Mostrar:** a página inicial e, se estiver confortável, a estrutura de módulos do projeto. Evite navegar por muitas pastas.

**Falar:**

> “O projeto usa Java 17, Spring Boot e Maven multimódulo. A solução separa domínio, aplicação, infraestrutura e apresentação. O domínio concentra as regras, a aplicação coordena os casos de uso, a infraestrutura implementa persistência e integrações, e o backend expõe a API e serve a interface. O banco relacional usado é PostgreSQL.”

> “Também temos cenários BDD com Cucumber para expressar regras de negócio. Eles complementam os testes, mas não significam que todas as telas e todos os fluxos de ponta a ponta estejam validados.”

**Não afirmar:** que todos os diagramas CML foram validados pelo Context Mapper; a documentação registra que essa validação ainda está pendente.

### 3. Estoque e insumos — 1:30 a 3:05

**Mostrar:**

1. Clique em **Estoque**.
2. Mostre **Visão geral**, especialmente os indicadores e a área de validade dos lotes.
3. Abra **Insumos** e mostre a lista.
4. Se estiver em ambiente de teste, cadastre um insumo fictício e mostre os campos de unidade, saldo e estoque mínimo.
5. Edite o registro e, se o ensaio tiver confirmado, demonstre inativar e reativar.
6. Abra **Estoque & lotes**. Mostre os formulários de recebimento e consumo sem gravar dados reais.

**Falar:**

> “Nesta área são mantidos os insumos e seus saldos. O cadastro permite informar unidade de medida, quantidade atual e estoque mínimo. O fluxo de edição e ativação do insumo foi exercitado no teste de navegador.”

> “O estoque por lote registra entrada, validade e fornecedor. Para o consumo, a regra FEFO prioriza os lotes válidos que vencem primeiro — primeiro a vencer, primeiro a sair. Movimentações e rastreabilidade devem ser demonstradas apenas com um lote de teste preparado.”

**Se mostrar o campo ‘Data da torra’, explicar:**

> “Torra é o processo de aquecer o grão verde para desenvolver aroma e sabor. A data da torra registra quando aquele lote de café foi torrado; ela é diferente da data de entrada e da data de validade.”

**F15 — frase de regra:**

> “O insumo pode ser inativado sem apagar seu histórico. A exclusão física é protegida quando há saldo ou vínculo com uma ficha técnica.”

**Cuidado:** a validação de navegador comprovou cadastro, edição, leitura, inativação e reativação de insumo. Não use essa evidência para afirmar que todos os formulários de lote, consumo e recall passaram por E2E.

### 4. Fornecedores e compras — 3:05 a 4:20

**Mostrar somente após ensaio em banco de demonstração:**

1. Abra `/gestao/fornecedores.html`.
2. Mostre busca, cadastro/edição e situação do fornecedor.
3. Abra `/gestao/compras.html`.
4. Se houver dados de teste, mostre a sequência de uma ordem: rascunho → emissão → recebimento com validade do lote.
5. Confirme no estoque se o lote recebido apareceu.

**Falar:**

> “O cadastro de fornecedores guarda CNPJ, contatos e prazo de entrega. A funcionalidade de compras permite criar um rascunho, emitir a ordem e registrar o recebimento. No recebimento, a validade é informada para que o lote entre no controle de estoque.”

> “A integração entre compras e estoque é importante porque o recebimento de uma ordem deve gerar a entrada dos lotes.”

**Se não conseguir completar o fluxo durante o ensaio, não crie dados durante a gravação.** Em vez disso, diga:

> “O fluxo está implementado na aplicação e coberto por cenários automatizados; a demonstração ponta a ponta com persistência precisa ser confirmada neste ambiente.”

### 5. Acesso e funcionários — 4:20 a 5:00

**Mostrar somente após confirmar o login válido:**

1. Abra `/gestao/login.html`.
2. Entre com uma conta fictícia de demonstração; não deixe a senha visível.
3. Mostre a tela de funcionários ou o perfil disponível e encerre a sessão, se essa ação estiver acessível.

**Falar:**

> “O módulo de acesso contempla autenticação por matrícula e gestão de funcionários e perfis. As regras documentadas incluem matrícula única, perfil obrigatório e armazenamento de senha criptografada.”

**Cuidado:** o teste de navegador registrado verificou a rejeição de credenciais inválidas. Só afirme que o login válido e os controles de perfil funcionam se você os tiver ensaiado.

### 6. Assinaturas, catálogo e promoções — 5:00 a 6:05

**Mostrar apenas as seções que responderem corretamente no ensaio:**

1. Em **Estoque**, abra **Assinaturas**.
2. Mostre os planos, a área de assinaturas e as preferências de café.
3. Se pertinente, mostre **Grãos de assinatura**, faixas de CEP e feriados.
4. Abra **Promoções** e mostre campanhas, cupons e a simulação de carrinho.

**Falar:**

> “A área de assinaturas reúne planos, preferências do café e operações relacionadas ao ciclo da assinatura. O catálogo apresentado aqui é o catálogo do clube, com torra, notas sensoriais e estoque.”

> “Na área de promoções, campanhas e cupons podem ser configurados, e o carrinho administrativo simula o cálculo do preço. A tela informa que o carrinho é uma simulação; cupons em compras reais só devem ser consumidos depois da confirmação do pagamento.”

> “As cobranças de assinatura dependem de um gateway configurado e não são simuladas. As notificações ficam pendentes na outbox: o sistema não envia e-mail ou SMS.”

**Cuidado:** cobranças de assinatura não estão simuladas e notificações não são enviadas. Não diga que houve cobrança ou envio real.

### 7. Pedidos e pagamentos — 6:05 a 6:55

**Antes de gravar:** tente o fluxo completo em ensaio. A validação atual encontrou produtos ativos sem setor de produção, o que impede adicionar um produto.

**Se o bloqueio continuar, mostre apenas a tela e diga:**

> “A interface organiza o pedido em cardápio, conferência, pagamento e acompanhamento. O ambiente atual ainda está sem o vínculo de alguns produtos com setores de produção; por isso, não vou apresentar pagamento e acompanhamento como um fluxo concluído. Essa integração está identificada como pendência.”

**Não simule uma confirmação de pagamento nem diga que o pedido foi concluído** se o sistema não tiver realmente concluído e persistido a operação.

### 8. Testes e encerramento — 6:55 a 7:40

**Mostrar:** opcionalmente, o resumo do relatório de testes, sem rolar por logs extensos.

**Falar:**

> “Na última execução documentada, a suíte Maven passou com 240 testes, incluindo 71 cenários Cucumber. Na validação de navegador, passaram os fluxos de navegação, rejeição de login inválido e manutenção de insumos. O teste de pedido falhou por falta de associação produto–setor, então essa parte continua pendente de validação ponta a ponta.”

> “Essa foi a apresentação do Sistema Cafeteria. Obrigado.”

## Como explicar as integrações externas

- **F06 — Adquirente de cartão:** o `GatewayDeCartaoSimulado` é um stub local: aprova até R$ 500,00 e recusa valores maiores, sem contatar uma adquirente real. Faça a demonstração somente se o fluxo de pagamento tiver sido ensaiado.
- **F01 — E-mail:** não há stub de envio. A outbox guarda notificações pendentes; não diga que um e-mail foi enviado.
- **F05 — QR Code:** não há stub de geração identificado. Não apresente um QR como resposta funcional do sistema.
- **F11 — Previsão do tempo:** não há stub de previsão identificado. Não apresente dados meteorológicos como resposta funcional do sistema.

Assim, não descreva as quatro integrações como mocks funcionais. No estado atual, somente o adquirente de cartão tem um simulador implementado.

## O que não declarar como concluído sem nova validação

- **Pedidos e pagamentos (F04/F06):** o teste E2E de pedido está bloqueado pelo vínculo produto–setor; pagamento e acompanhamento não foram testados com sucesso nesse fluxo.
- **Cardápio e produtos (F12):** as regras de domínio e aplicação têm cenários BDD; a interface e o fluxo completo de ficha técnica ainda precisam de validação ponta a ponta.
- **Grãos (F19):** o catálogo atual está ligado ao contexto de assinatura; variedade e origem, citadas na história, não aparecem no modelo descrito na avaliação.
- **F05, F08, F09, F11, F13, F17 e F18:** a documentação não contém evidência suficiente de fluxo completo. F09 é citado como ainda inexistente no documento do integrante.
- **F07:** a avaliação registra implementação parcial.
- **Assinaturas e promoções (F01/F02):** não afirme que gateway, notificações e todas as regras promocionais estão integrados sem ensaio; há partes simuladas.

## Checklist final do vídeo

- [ ] A gravação abre com o nome do sistema e objetivo.
- [ ] Os fluxos escolhidos foram ensaiados no mesmo ambiente.
- [ ] Nenhuma senha, token, dado pessoal ou informação real aparece.
- [ ] Não há dados de teste sujos ou operações irreversíveis no banco usado.
- [ ] O vídeo não afirma que testes de unidade/BDD equivalem a validação de todas as telas.
- [ ] O arquivo está publicado com permissão de acesso para o professor.
- [ ] O link foi aberto em uma janela anônima ou por outra conta antes do envio.

## Referências do projeto

- [Avaliação dos requisitos e estado das funcionalidades](organizacao-e-funcionalidades.md)
- [Relatório de validação runtime](../relatorios/runtime-validation-report.md)
- [Guia simples do código e das funcionalidades](../guia-do-codigo.md)
