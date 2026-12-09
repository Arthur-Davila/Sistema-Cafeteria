# Sistema Cafeteria

Sistema web para gestão de cafeteria, desenvolvido em Java 17, Spring Boot, Maven multimódulo e PostgreSQL/JPA.

## Módulos

- `dominio-*`: modelos, regras e contratos do domínio.
- `aplicacao`: casos de uso, portas e testes unitários/BDD.
- `infraestrutura`: persistência JPA e adaptadores.
- `frontend`: fonte única das telas HTML, CSS, JavaScript e imagens.
- `apresentacao-backend`: API REST; o Maven empacota os arquivos de `frontend/` em `static/` para servi-los pelo Spring Boot.

## Executar localmente

Requisitos: JDK 17 ou superior compatível com `--release 17`, Maven e Docker.

```powershell
docker compose up -d
mvn clean test
mvn install -DskipTests
Set-Location apresentacao-backend
mvn spring-boot:run
```

Abra `http://localhost:8080/`. A página de login é `http://localhost:8080/gestao/login.html`. As credenciais iniciais são configuráveis por `GERENTE_MATRICULA` e `GERENTE_SENHA`; os valores locais padrão estão em `apresentacao-backend/src/main/resources/application.properties`.

O PostgreSQL local usa a configuração de desenvolvimento de `docker-compose.yml`. Para outra instância, defina `DB_URL`, `DB_USER` e `DB_PASSWORD`.

## Testes

```powershell
mvn clean test
```

O Cucumber roda no módulo `aplicacao`; o relatório HTML é gerado em `aplicacao/target/cucumber-relatorio.html`. Para executar apenas os módulos necessários à aplicação:

```powershell
mvn -pl aplicacao -am test
```

Os cenários F12/F15/F19 usam os serviços reais e repositórios em memória. Eles validam regras da aplicação, mas não substituem testes HTTP com JPA/PostgreSQL ou testes de navegador.

### Testes E2E no navegador

Com a aplicação já iniciada em outro terminal, execute no PowerShell:

```powershell
Set-Location frontend
npm ci
npx.cmd playwright install chromium
$env:BASE_URL = "http://localhost:8080"
npm.cmd test
Remove-Item Env:\BASE_URL
```

Os testes Playwright cobrem navegação, rejeição de login inválido, cadastro/edição/reativação de insumo e o fluxo de pedido/pagamento. Consulte [runtime-validation-report.md](docs/relatorios/runtime-validation-report.md) para os resultados e limitações da última execução.

## Documentação

O [índice da documentação](docs/README.md) reúne requisitos, entrega acadêmica, arquitetura, protótipos, validações e registros de uso de IA.

Para entender como o código está dividido e acompanhar uma funcionalidade da tela até o banco, consulte o [guia simples do código](docs/guia-do-codigo.md).

Antes da entrega, confira o acesso ao repositório no GitHub, a distribuição da cota de funcionalidades por integrante, a validação dos arquivos CML e a inclusão das conversas reais com IA de cada integrante.
