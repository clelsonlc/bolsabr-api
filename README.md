📈 BolsaBR API

API RESTful desenvolvida em Java 21 e Spring Boot para gestão de operações de renda variável na B3, rateio proporcional de notas de corretagem com ajuste de centavos e relatórios financeiros (posição em custódia, preço médio ponderado e apuração de lucro/prejuízo líquido).

🚀 Tecnologias e Ferramentas

• Linguagem: Java 21 (Records, Streams, BigDecimal com RoundingMode.HALF_EVEN)
• Framework: Spring Boot (Web, Validation, Data JPA)
• Banco de Dados: MySQL 8+
• Versionamento de Banco (Migrations): Flyway (V1 e V2)
• Documentação Interativa: Springdoc OpenAPI (Swagger UI)
• Testes Automatizados: JUnit 5 e Mockito
• Observabilidade: Logs estruturados com SLF4J / Logback
• Gerenciador de Dependências: Maven

🏗️ Arquitetura e Regras de Negócio

O projeto segue a arquitetura em camadas com separação de responsabilidades entre escrita e leitura:
• controller: Exposição dos endpoints REST (OperacaoController, NotaController e RelatorioController) e validação de contratos (@Valid).
• service: Regras de negócio transacionais (OperacaoService, NotaService e RelatorioService).
• repository: Camada de persistência com Spring Data JPA e consultas derivadas.
• model: Entidades JPA (Operacao, Nota) e domínio (TipoOperacao).
• dto: Objetos imutáveis (record) para requisições, respostas e padronização de erros.
• exception: Tratamento global de exceções HTTP (@RestControllerAdvice).
• config: Configuração da documentação OpenAPI.

Destaques de Domínio Financeiro

1. Rateio Proporcional de Taxas: Ao registrar a nota do dia (dataPregao), o valor total das taxas é distribuído proporcionalmente ao volume financeiro de cada operação daquela data, atribuindo eventuais resíduos de arredondamento à operação de maior volume financeiro.
2. Integridade de Pregão Fechado: Operações vinculadas a uma data com nota fechada ficam bloqueadas contra edição ou exclusão até que a nota seja estornada.
3. Preço Médio Ponderado e Apuração: Incorpora as taxas rateadas ao custo de aquisição nas compras, mantém o preço médio inalterado nas vendas parciais e apura o resultado líquido descontando as taxas de venda.

⚙️ Como Executar Localmente


Pré-requisitos

• JDK 21 instalado
• MySQL 8+ rodando localmente
• Maven (ou uso do wrapper mvnw incluso)

1. Clonar o repositório

bash
git clone https://github.com/clelsonlc/bolsabr.git
cd bolsabr
Use o código com cuidado.

2. Configurar as credenciais do banco

Crie um banco de dados vazio no MySQL chamado bolsa_db (ou deixe o Spring criá-lo automaticamente) e configure suas credenciais via variáveis de ambiente (DB_URL, DB_USERNAME, DB_PASSWORD) ou criando o arquivo privado src/main/resources/application-local.properties:
properties
spring.datasource.password=sua_senha_mysql
Use o código com cuidado.

3. Executar a aplicação

Ative o perfil local na sua IDE ou execute pelo terminal:
• Windows:cmd
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
Use o código com cuidado.
• Linux / Mac:bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
Use o código com cuidado.
O Flyway executará automaticamente os scripts V1__create_table_notas.sql e V2__create_table_operacoes.sql na inicialização.

📖 Documentação e Endpoints (Swagger)

Com a aplicação em execução, acesse a documentação interativa no navegador para testar os endpoints:
• Swagger UI: http://localhost:8080/swagger-ui.html

1. Operações (/api/v1/operacoes)


Método	Endpoint	Descrição
POST
/api/v1/operacoes	Registra uma nova compra ou venda (com taxa inicial zerada).
GET
/api/v1/operacoes	Lista todas as operações ou filtra por data (?data=AAAA-MM-DD).
GET
/api/v1/operacoes/{id}	Busca uma operação específica pelo ID.
PUT
/api/v1/operacoes/{id}	Atualiza uma operação (permitido apenas se o pregão estiver aberto).
DELETE
/api/v1/operacoes/{id}	Exclui uma operação (permitido apenas se o pregão estiver aberto).


Exemplo de Requisição (POST /api/v1/operacoes)

json
{
"dataOperacao": "2026-12-18",
"ticker": "BBAS3",
"tipoOperacao": "COMPRA",
"quantidade": 100,
"precoUnitario": 28.50
}
Use o código com cuidado.

2. Notas de Corretagem (/api/v1/notas)


Método	Endpoint	Descrição
POST
/api/v1/notas	Lança a nota do dia e executa o rateio proporcional das taxas nas operações da data.
GET
/api/v1/notas	Lista todas as notas de corretagem lançadas.
DELETE
/api/v1/notas/{dataPregao}	Exclui a nota do dia e zera novamente as taxas das operações daquela data.


Exemplo de Requisição (POST /api/v1/notas)

json
{
"dataPregao": "2026-12-18",
"valorTotalTaxas": 10.01
}
Use o código com cuidado.

3. Relatórios e Consultas (/api/v1/relatorios)


Método	Endpoint	Descrição
GET
/api/v1/relatorios/posicao	Retorna a posição atual em custódia, custo total e preço médio por ticker.
GET
/api/v1/relatorios/vendas	Apura o lucro ou prejuízo líquido realizado em cada operação de venda.
GET
/api/v1/relatorios/extrato	Extrato cronológico filtrado por ?ticker=BBAS3&inicio=2026-12-01&fim=2026-12-31.


🧪 Executar Testes Unitários

Para rodar a suíte de testes automatizados (JUnit 5 + Mockito) cobrindo CRUD, rateio proporcional, ajuste de resíduo, preço médio e apuração de vendas:
• Windows:cmd
mvnw.cmd test
Use o código com cuidado.
• Linux / Mac:bash
./mvnw test
Use o código com cuidado.