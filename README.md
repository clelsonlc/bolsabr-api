📈 BolsaBR API

API RESTful desenvolvida em Java 21 e Spring Boot para gestão de operações de renda variável na B3, rateio proporcional de notas de corretagem com ajuste de centavos, controle de acesso via Spring Security + JWT e relatórios financeiros (posição em custódia, preço médio ponderado e apuração de lucro/prejuízo líquido).

🚀 Tecnologias e Ferramentas

• Linguagem: Java 21 (Records, Streams, BigDecimal com RoundingMode.HALF_EVEN)
• Framework: Spring Boot (Web, Validation, Data JPA, Security)
• Autenticação e Segurança: Spring Security (Stateless), JWT (JJWT) e criptografia de senhas com BCrypt
• Banco de Dados: MySQL 8+
• Versionamento de Banco (Migrations): Flyway (V1, V2 e V3)
• Documentação Interativa: Springdoc OpenAPI (Swagger UI com suporte a Bearer Token)
• Testes Automatizados: JUnit 5 e Mockito
• Observabilidade: Logs estruturados com SLF4J / Logback
• Contêineres: Docker e Docker Compose
• Gerenciador de Dependências: Maven

🏗️ Arquitetura e Regras de Negócio

O projeto segue a arquitetura em camadas com separação de responsabilidades entre escrita, leitura e segurança:
• controller: Exposição dos endpoints REST (AuthController, OperacaoController, NotaController e RelatorioController) e validação de contratos (@Valid).
• service: Regras de negócio transacionais (OperacaoService, NotaService e RelatorioService).
• security: Configuração de filtros HTTP (SecurityFilter), geração/validação de tokens (TokenService) e regras de autorização (SecurityConfig).
• repository: Camada de persistência com Spring Data JPA e consultas derivadas.
• model: Entidades JPA (Operacao, Nota, Usuario) e domínio (TipoOperacao).
• dto: Objetos imutáveis (record) para requisições, respostas, credenciais e padronização de erros.
• exception: Tratamento global de exceções HTTP (@RestControllerAdvice).
• config: Configuração da documentação OpenAPI e esquema de segurança JWT.

Destaques de Domínio e Segurança

1. Rateio Proporcional de Taxas: Ao registrar a nota do dia (dataPregao), o valor total das taxas é distribuído proporcionalmente ao volume financeiro de cada operação daquela data, atribuindo eventuais resíduos de arredondamento à operação de maior volume financeiro.
2. Integridade de Pregão Fechado: Operações vinculadas a uma data com nota fechada ficam bloqueadas contra edição ou exclusão até que a nota seja estornada.
3. Preço Médio Ponderado e Apuração: Incorpora as taxas rateadas ao custo de aquisição nas compras, mantém o preço médio inalterado nas vendas parciais e apura o resultado líquido descontando as taxas de venda.
4. Controle de Acesso Stateless (JWT): Consultas (GET) são públicas, enquanto operações de escrita (POST, PUT, DELETE) exigem autenticação via token JWT.

⚙️ Como Executar o Projeto


🐳 Opção 1: Executar com Docker (Recomendado)

Não é necessário ter Java ou MySQL instalados localmente. Com o Docker em execução, basta rodar na raiz do projeto:
bash
docker compose up --build
Use o código com cuidado.
A API estará disponível em http://localhost:8080 e o Swagger UI em http://localhost:8080/swagger-ui.html.
Para encerrar os contêineres:
bash
docker compose down
Use o código com cuidado.

💻 Opção 2: Executar Localmente (Sem Docker)


Pré-requisitos

• JDK 21 instalado
• MySQL 8+ rodando localmente
• Maven (ou uso do wrapper mvnw incluso)

1. Clonar o repositório

bash
git clone https://github.com/clelsonlc/bolsabr.git
cd bolsabr
Use o código com cuidado.
(Substitua SEU-USUARIO pelo seu nome de usuário do GitHub).

2. Configurar as credenciais

Crie um banco de dados vazio no MySQL chamado bolsa_db (ou deixe o Spring criá-lo automaticamente) e configure suas credenciais via variáveis de ambiente (DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET) ou criando o arquivo privado src/main/resources/application-local.properties:
properties
spring.datasource.password=sua_senha_mysql
jwt.secret=sua-chave-secreta-com-pelo-menos-32-caracteres
Use o código com cuidado.

3. Executar a aplicação

Ative o perfil local na sua IDE ou execute pelo terminal:
• Windows:cmd
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
Use o código com cuidado.
• Linux / Mac:bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
Use o código com cuidado.
O Flyway executará automaticamente os scripts V1, V2 e V3 na inicialização.

🔐 Autenticação e Endpoints (Swagger)

Com a aplicação em execução, acesse a documentação interativa no navegador:
• Swagger UI: http://localhost:8080/swagger-ui.html

Como Autenticar no Swagger

1. Crie um usuário em POST /api/v1/auth/registrar.
2. Faça login em POST /api/v1/auth/login e copie o token retornado.
3. Clique no botão Authorize no topo direito do Swagger, cole o token e confirme. Todas as requisições POST, PUT e DELETE passarão a enviar o cabeçalho Authorization: Bearer <token>.

1. Autenticação (/api/v1/auth) — Público


Método	Endpoint	Descrição
POST
/api/v1/auth/registrar	Cadastra um novo usuário com senha criptografada (BCrypt).
POST
/api/v1/auth/login	Autentica o usuário e devolve o token JWT.


Exemplo de Requisição (POST /api/v1/auth/login)

json
{
"login": "clelson",
"senha": "123"
}
Use o código com cuidado.

2. Operações (/api/v1/operacoes) — Escrita Protegida (JWT)


Método	Endpoint	Acesso	Descrição
POST
/api/v1/operacoes	Autenticado	Registra uma nova compra ou venda (com taxa inicial zerada).
GET
/api/v1/operacoes	Público	Lista todas as operações ou filtra por data (?data=AAAA-MM-DD).
GET
/api/v1/operacoes/{id}	Público	Busca uma operação específica pelo ID.
PUT
/api/v1/operacoes/{id}	Autenticado	Atualiza uma operação (permitido apenas se o pregão estiver aberto).
DELETE
/api/v1/operacoes/{id}	Autenticado	Exclui uma operação (permitido apenas se o pregão estiver aberto).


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

3. Notas de Corretagem (/api/v1/notas) — Escrita Protegida (JWT)


Método	Endpoint	Acesso	Descrição
POST
/api/v1/notas	Autenticado	Lança a nota do dia e executa o rateio proporcional das taxas.
GET
/api/v1/notas	Público	Lista todas as notas de corretagem lançadas.
DELETE
/api/v1/notas/{dataPregao}	Autenticado	Exclui a nota do dia e zera novamente as taxas das operações.


Exemplo de Requisição (POST /api/v1/notas)

json
{
"dataPregao": "2026-12-18",
"valorTotalTaxas": 10.01
}
Use o código com cuidado.

4. Relatórios e Consultas (/api/v1/relatorios) — Público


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