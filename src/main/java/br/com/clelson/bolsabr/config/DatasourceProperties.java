package br.com.clelson.bolsabr.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "spring.datasource")
public record DatasourceProperties(
        @NotBlank(message = "A URL do banco de dados (DB_URL) não foi configurada!")
        String url,

        @NotBlank(message = "O usuário do banco de dados (DB_USERNAME) não foi configurado!")
        String username,

        @NotBlank(message = "A senha do banco de dados (DB_PASSWORD) não foi configurada!")
        String password
) {}
