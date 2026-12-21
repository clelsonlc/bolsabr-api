package br.com.clelson.bolsabr.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        String descricaoApi = """
                API REST para controle de operações da B3, rateio proporcional de notas de corretagem, \
                gestão de eventos corporativos e apuração de custódia e lucro líquido.

                ### Funcionamento Interno e Regras de Negócio

                * **Lançamento de Operações (`/api/v1/operacoes`):**
                  * Suporta operações de pregão (`COMPRA` e `VENDA`) e eventos corporativos (`BONIFICACAO`).
                  * Tickers são automaticamente normalizados para letras maiúsculas e sem espaços extras.
                  * Toda operação nasce com `valorTaxas = 0.0000` até que a nota de corretagem do dia seja processada.

                * **Rateio de Notas de Corretagem (`/api/v1/notas`):**
                  * Ao lançar uma nota para uma data de pregão, a API localiza apenas operações rateáveis (`COMPRA` e `VENDA`) daquele dia, ignorando eventos como `BONIFICACAO`.
                  * As taxas totais da nota são distribuídas proporcionalmente ao volume financeiro (`quantidade × preço unitário`) de cada operação com 4 casas decimais (`HALF_EVEN`).
                  * **Absorção de Resíduo:** Eventuais diferenças de centavos geradas por dízimas periódicas são somadas ou subtraídas automaticamente na operação de maior volume financeiro do pregão, garantindo que a soma das taxas rateadas bata exatamente com o valor total da nota.
                  * **Exclusão / Estorno:** Ao excluir uma nota, as taxas das operações daquele pregão são zeradas automaticamente, reabrindo a data para edições.

                * **Cálculo de Preço Médio e Relatórios (`/api/v1/relatorios`):**
                  * Processa todo o histórico em ordem cronológica (`dataOperacao` e ordem de registro) utilizando precisão interna de 6 casas decimais e exibição final em 4 casas decimais.
                  * `COMPRA` incorpora o preço unitário e as taxas rateadas ao custo médio ponderado.
                  * `BONIFICACAO` adiciona quantidade e incorpora o custo unitário atribuído pelo emissor sem incluir taxas.
                  * `VENDA` reduz a custódia mantendo o preço médio unitário inalterado (zerando o PM caso a posição seja totalmente liquidada) e apura o lucro ou prejuízo líquido descontando taxas.

                ### Condições e Restrições

                * **Trava de Pregão Fechado:** Não é permitido incluir, alterar ou excluir operações de pregão (`COMPRA` ou `VENDA`) em datas que já possuam nota de corretagem lançada (retorna `409 Conflict`). Para modificar essas operações, exclua a nota do dia primeiro.
                * **Exceção para Eventos Corporativos:** Lançamentos do tipo `BONIFICACAO` não participam do rateio de notas e podem ser registrados ou excluídos mesmo em datas com pregão fechado.
                * **Nota Única por Pregão:** Cada data de pregão aceita apenas uma nota consolidada (`409 Conflict` em caso de duplicidade) e exige ao menos uma operação rateável cadastrada no dia (`400 Bad Request` caso contrário).

                ### Segurança e Auditoria

                * **Autenticação JWT (Bearer):** Endpoints de leitura (`GET`) e autenticação (`/api/v1/auth/**`) são públicos. Operações de escrita (`POST`, `PUT`, `DELETE`) exigem token JWT válido no cabeçalho `Authorization` (`401 Unauthorized` quando ausente ou expirado).
                * **Auditoria Automática:** Todas as criações e alterações nas tabelas `operacoes` e `notas` registram automaticamente o usuário autenticado e a data/hora da operação no banco de dados.
                """;

        return new OpenAPI()
                .info(new Info()
                        .title("BolsaBR API")
                        .version("1.0")
                        .description(descricaoApi)
                )
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
