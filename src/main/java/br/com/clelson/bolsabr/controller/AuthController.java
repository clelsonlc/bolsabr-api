package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.LoginRequest;
import br.com.clelson.bolsabr.dto.TokenResponse;
import br.com.clelson.bolsabr.model.Usuario;
import br.com.clelson.bolsabr.repository.UsuarioRepository;
import br.com.clelson.bolsabr.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrar(@RequestBody @Valid LoginRequest request) {
        if (usuarioRepository.findByLogin(request.login()).isPresent()) {
            throw new IllegalArgumentException("Login já cadastrado.");
        }
        String senhaCriptografada = passwordEncoder.encode(request.senha());
        usuarioRepository.save(new Usuario(request.login(), senhaCriptografada, "ROLE_ADMIN"));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        var credenciais = new UsernamePasswordAuthenticationToken(request.login(), request.senha());
        authenticationManager.authenticate(credenciais);

        String token = tokenService.gerarToken(request.login());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
