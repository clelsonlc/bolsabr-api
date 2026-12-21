package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.LoginRequest;
import br.com.clelson.bolsabr.dto.TokenResponse;
import br.com.clelson.bolsabr.model.Usuario;
import br.com.clelson.bolsabr.repository.UsuarioRepository;
import br.com.clelson.bolsabr.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AutenticacaoService(UsuarioRepository usuarioRepository,
                               PasswordEncoder passwordEncoder,
                               AuthenticationManager authenticationManager,
                               TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @Transactional
    public void registrar(LoginRequest request) {
        if (usuarioRepository.findByLogin(request.login()).isPresent())
            throw new IllegalArgumentException("Login já cadastrado.");
        String senhaCriptografada = passwordEncoder.encode(request.senha());
        Usuario novoUsuario = new Usuario(request.login(), senhaCriptografada, "ROLE_ADMIN");
        usuarioRepository.save(novoUsuario);
    }

    public TokenResponse autenticar(LoginRequest request) {
        var credenciais = new UsernamePasswordAuthenticationToken(request.login(), request.senha());
        authenticationManager.authenticate(credenciais);
        String token = tokenService.gerarToken(request.login());
        return new TokenResponse(token);
    }
}
