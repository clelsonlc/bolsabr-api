package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.LoginRequest;
import br.com.clelson.bolsabr.dto.TokenResponse;
import br.com.clelson.bolsabr.model.Usuario;
import br.com.clelson.bolsabr.repository.UsuarioRepository;
import br.com.clelson.bolsabr.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    @Test
    @DisplayName("Deve registrar um novo usuário com senha criptografada com sucesso")
    void deveRegistrarNovoUsuarioComSucesso() {
        // Arrange
        LoginRequest request = new LoginRequest("clelson", "senha123");
        when(usuarioRepository.findByLogin("clelson")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha123")).thenReturn("senhaCriptografadaHash");

        // Act
        autenticacaoService.registrar(request);

        // Assert
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository, times(1)).save(usuarioCaptor.capture());

        Usuario usuarioSalvo = usuarioCaptor.getValue();
        assertEquals("clelson", usuarioSalvo.getUsername());
        assertEquals("senhaCriptografadaHash", usuarioSalvo.getPassword());
        assertEquals("ROLE_ADMIN", usuarioSalvo.getRole()); // Ajuste o getter conforme sua entidade
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar registrar login já existente")
    void deveLancarExcecaoQuandoLoginJaCadastrado() {
        // Arrange
        LoginRequest request = new LoginRequest("clelson", "senha123");
        Usuario usuarioExistente = new Usuario("clelson", "hash", "ROLE_ADMIN");
        when(usuarioRepository.findByLogin("clelson")).thenReturn(Optional.of(usuarioExistente));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> autenticacaoService.registrar(request)
        );

        assertEquals("Login já cadastrado.", exception.getMessage());
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve autenticar credenciais válidas e retornar TokenResponse")
    void deveAutenticarERetornarTokenComSucesso() {
        // Arrange
        LoginRequest request = new LoginRequest("clelson", "senha123");
        String tokenEsperado = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
        when(tokenService.gerarToken("clelson")).thenReturn(tokenEsperado);

        // Act
        TokenResponse response = autenticacaoService.autenticar(request);

        // Assert
        assertNotNull(response);
        assertEquals(tokenEsperado, response.token());
        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenService, times(1)).gerarToken("clelson");
    }

    @Test
    @DisplayName("Deve propagar exceção e não gerar token quando credenciais forem inválidas")
    void deveLancarExcecaoQuandoCredenciaisInvalidas() {
        // Arrange
        LoginRequest request = new LoginRequest("clelson", "senhaErrada");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas"));

        // Act & Assert
        assertThrows(
                BadCredentialsException.class,
                () -> autenticacaoService.autenticar(request)
        );

        verify(tokenService, never()).gerarToken(any());
    }
}
