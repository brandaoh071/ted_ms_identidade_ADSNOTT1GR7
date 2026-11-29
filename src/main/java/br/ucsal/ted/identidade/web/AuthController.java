package br.ucsal.ted.identidade.web;

import br.ucsal.ted.compartilhado.seguranca.UsuarioLogado;
import br.ucsal.ted.identidade.aplicacao.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return TokenResponse.de(authService.autenticar(request.login(), request.senha()));
    }

    @GetMapping("/me")
    public UsuarioLogadoResponse me() {
        return UsuarioLogadoResponse.de(UsuarioLogado.atual());
    }
}
