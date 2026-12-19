package br.com.clelson.bolsabr.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        @NotBlank(message = "A variável JWT_SECRET não foi configurada!")
        @Size(min = 32, message = "A chave JWT_SECRET deve ter no mínimo 32 caracteres.")
        String secret,

        @Positive(message = "O tempo de expiração do token deve ser maior que zero.")
        long expirationMs
) {}
