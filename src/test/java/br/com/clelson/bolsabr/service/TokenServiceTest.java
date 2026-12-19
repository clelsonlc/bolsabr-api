package br.com.clelson.bolsabr.security;

import br.com.clelson.bolsabr.config.JwtProperties;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    // Chave de teste com pelo menos 32 caracteres (exigência do algoritmo HMAC-SHA256)
    private static final String CHAVE_TESTE = "chave-secreta-de-teste-unitario-bolsabr-2026";

    @Test
    @DisplayName("Deve gerar token JWT válido e extrair o login corretamente")
    void deveGerarEValidarTokenComSucesso() {
        // 1. Arrange
        JwtProperties properties = new JwtProperties(CHAVE_TESTE, 3600000L); // 1 hora
        TokenService tokenService = new TokenService(properties);

        // 2. Act
        String token = tokenService.gerarToken("clelson");
        String loginExtraido = tokenService.validarEObterLogin(token);

        // 3. Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("clelson", loginExtraido);
    }

    @Test
    @DisplayName("Deve lançar ExpiredJwtException quando o token estiver expirado")
    void deveLancarExcecaoParaTokenExpirado() throws InterruptedException {
        // Arrange: expiração de 1 milissegundo para forçar o vencimento imediato
        JwtProperties properties = new JwtProperties(CHAVE_TESTE, 1L);
        TokenService tokenService = new TokenService(properties);

        String token = tokenService.gerarToken("clelson");
        Thread.sleep(10); // Aguarda 10ms para garantir que o token venceu

        // Act & Assert
        assertThrows(ExpiredJwtException.class, () -> tokenService.validarEObterLogin(token));
    }

    @Test
    @DisplayName("Deve rejeitar token adulterado ou assinado com outra chave secreta")
    void deveRejeitarTokenComAssinaturaInvalida() {
        // Arrange: gera o token com uma chave e tenta validar com outra diferente
        TokenService geradorOriginal = new TokenService(new JwtProperties(CHAVE_TESTE, 3600000L));
        TokenService validadorOutraChave = new TokenService(
                new JwtProperties("outra-chave-diferente-com-mais-de-32-caracteres", 3600000L)
        );

        String token = geradorOriginal.gerarToken("clelson");

        // Act & Assert
        assertThrows(JwtException.class, () -> validadorOutraChave.validarEObterLogin(token));
    }
}
