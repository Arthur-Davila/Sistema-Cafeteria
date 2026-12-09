?# Integrante 6: Acesso, Fornecedores e Compras

Funcionalidades: **F14 Gestão de Funcionários** (Baixa), **F16 Gestão de Fornecedores** (Baixa) e **F10 Gestão de Compras de Insumos** (Média). A cota é 1 Média + 2 Baixas.

## Onde está cada coisa

| Camada (arquitetura limpa) | Módulo | O que tem |
|---|---|---|
| Domínio | `dominio-acesso` | `Funcionario`, `Matricula`, `PerfilAcesso`, `CodificadorSenha` (porta) |
| Domínio | `dominio-compras` | `Fornecedor`, `Cnpj`, `Contato`, `OrdemCompra`, `ItemOrdemCompra`, evento `OrdemCompraRecebida` |
| Aplicação | `aplicacao` → `acesso`, `compras`, `cadastro` | Casos de uso (`FuncionarioService`, `FornecedorService`, `OrdemCompraService`), portas dos repositórios, padrões |
| Infraestrutura | `infraestrutura` → `acesso`, `compras` | Entidades JPA, repositórios Spring Data, adaptadores, BCrypt |
| Apresentação | `apresentacao-backend` → `acesso`, `compras` e `static/gestao` | API REST e telas web |
| Modelo DDD | `acesso-compras.cml` | Contextos Acesso e Compras, agregados e mapa de contextos |
| BDD | `aplicacao/src/test/resources/features` | `funcionarios.feature`, `fornecedores.feature`, `compras.feature` (32 cenários) |

O domínio não depende de nenhum framework. A aplicação conversa com o banco só através de interfaces (portas). A infraestrutura implementa essas interfaces.

## Regras de negócio e onde são garantidas

| Regra | Onde |
|---|---|
| F14 RN1 Matrícula única | `CadastroFuncionario.verificarUnicidade` |
| F14 RN2 Perfil obrigatório | construtor de `Funcionario` |
| F14 RN3 Senha com mínimo de 8 caracteres e criptografada | `Funcionario.validarSenha` + `CodificadorSenhaBCrypt` |
| Extra: o sistema nunca fica sem gerente ativo | `FuncionarioService.exigirOutroGerenteAtivo` |
| F16 RN1 CNPJ válido e único | `Cnpj` (dígitos verificadores) + `CadastroFornecedor.verificarUnicidade` |
| F16 RN2 Fornecedor com ordens só pode ser inativado | `FornecedorService.excluir` |
| F10 RN1 Recebimento dá entrada no estoque com lote e validade | `OrdemCompra.receber` → evento → `EntradaEstoqueObserver` → `EstoqueService.receberLote` (do integrante 2) |
| F10 RN2 Só fornecedor ativo e sem conta atrasada | `OrdemCompraService.exigirFornecedorApto` |

## Padrões de projeto

**Template Method:** `aplicacao/.../cadastro/CadastroTemplate.java`. O método `cadastrar()` é `final` e fixa o roteiro: validar, conferir unicidade, criar, salvar e, se preciso, fazer algo depois. `CadastroFuncionario` e `CadastroFornecedor` preenchem só os passos que mudam. Outros cadastros do grupo (Insumos, Grãos, Mesas) podem estender a mesma classe.

**Observer:** `aplicacao/.../compras/evento/`. O sujeito é o `PublicadorOrdemCompraRecebida`, que guarda a lista de observadores e avisa todos quando uma ordem é recebida. Há dois observadores:

- `EntradaEstoqueObserver` cria os lotes no estoque.
- `RegistroRecebimentoObserver` grava no log.

Compras não conhece o Estoque, só avisa. Para incluir um novo interessado, basta criar uma classe nova, sem mexer em Compras.

## Integração com o grupo

- **Estoque (integrante 2):** o recebimento chama `EstoqueService.receberLote`. Quando um insumo atingir o ponto de pedido (F03 RN3), o estoque deve chamar `OrdemCompraService.gerarRascunhoAutomatico(...)` ou `POST /api/compras/ordens/rascunho-automatico`. O prazo de entrega do fornecedor, usado no cálculo, está em `Fornecedor.getPrazoEntregaDias()`.
- **Insumos (integrante 4):** a tela de compras lista os insumos de `GET /api/insumos`. Se o insumo não tiver `codigo`, a tela usa `INS-<id>`.
- **Contas a Pagar (F09, extra):** ainda não existe. `ContasAtrasadasProvisorio` responde "não tem conta atrasada". Quando o F09 for feito, troque só essa classe.
- **Login:** todas as telas podem usar `POST /api/acesso/login` e mandar a matrícula no cabeçalho `X-Matricula` para registrar quem fez a operação.

## Como rodar

```bash
docker compose up -d          # sobe o PostgreSQL
mvn clean install             # compila e roda os testes (inclui os cenários do Cucumber)
cd apresentacao-backend && mvn spring-boot:run
```

Abra <http://localhost:8081/gestao/login.html> e entre com a matrícula **ADMIN** e a senha **admin1234**. Esse gerente é criado na primeira execução. Troque a senha em "Trocar senha".

Só os cenários BDD: rode a classe `ExecutarCenariosBddTest`. O relatório sai em `aplicacao/target/cucumber-relatorio.html`.

## API

| Método | Caminho | História |
|---|---|---|
| POST | `/api/acesso/login` | F14.4 |
| PUT | `/api/acesso/senha` (cabeçalho `X-Matricula`) | F14.5 |
| GET / POST | `/api/funcionarios` | F14.1 |
| PUT | `/api/funcionarios/{matricula}/perfil` | F14.2 |
| POST | `/api/funcionarios/{matricula}/inativar` · `/reativar` | F14.3 |
| GET | `/api/fornecedores?busca=` | F16.4 |
| POST | `/api/fornecedores` | F16.1 |
| PUT | `/api/fornecedores/{id}` · `/{id}/contatos` | F16.2 |
| POST | `/api/fornecedores/{id}/inativar` · DELETE `/api/fornecedores/{id}` | F16.3 / RN2 |
| GET | `/api/compras/ordens?status=` | F10.5 |
| POST | `/api/compras/ordens` (cabeçalho `X-Matricula`) | F10.1 |
| POST | `/api/compras/ordens/rascunho-automatico` | F10.2 |
| POST | `/api/compras/ordens/{id}/emitir` | F10.1 / F10.3 |
| POST | `/api/compras/ordens/{id}/receber` (cabeçalho `X-Matricula`) | F10.4 / RN1 |
| POST | `/api/compras/ordens/{id}/cancelar` | F10.5 |

## Roteiro de apresentação (uns 5 minutos)

1. **Domínio (30 s):** "Fiquei com o contexto de Acesso, que cuida de quem entra no sistema, e com o de Compras, que cuida de fornecedores e ordens de compra. Os dois estão no `acesso-compras.cml`."
2. **Login e funcionários (1 min):** entrar como ADMIN, cadastrar um funcionário, tentar repetir a matrícula (RN1) e mostrar que a senha fica criptografada (RN3).
3. **Fornecedores (1 min):** cadastrar com o CNPJ `11.222.333/0001-81`, tentar um CNPJ inválido (RN1) e tentar excluir um fornecedor que já tem ordem (RN2), que só deixa inativar.
4. **Compras (1 min 30 s):** criar a ordem, emitir e receber informando a validade. Mostrar que o lote apareceu no estoque (RN1). Inativar o fornecedor e mostrar que a ordem fica bloqueada (RN2).
5. **Padrões (1 min):** abrir `CadastroTemplate` (Template Method) e `PublicadorOrdemCompraRecebida` (Observer).
6. **Testes (30 s):** rodar `ExecutarCenariosBddTest` e mostrar os 32 cenários passando.

**Perguntas prováveis**

- *Por que a regra de CNPJ único não está na entidade?* Porque precisa consultar o banco. Pelo critério do documento, isso a coloca no caso de uso.
- *Por que Observer e não chamar o estoque direto?* Para Compras não depender de Estoque. Quem quiser reagir ao recebimento se registra como observador.
- *E a conta atrasada?* O F09 é extra. Por isso deixei uma porta (`ConsultaContasAtrasadas`) com uma implementação provisória. Os testes simulam a conta atrasada.
