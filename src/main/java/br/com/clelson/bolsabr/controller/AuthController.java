package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.LoginRequest;
import br.com.clelson.bolsabr.dto.TokenResponse;
import br.com.clelson.bolsabr.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AutenticacaoService autenticacaoService;

    public AuthController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrar(@RequestBody @Valid LoginRequest request) {
        autenticacaoService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        TokenResponse tokenResponse = autenticacaoService.autenticar(request);
        return ResponseEntity.ok(tokenResponse);
    }
}
