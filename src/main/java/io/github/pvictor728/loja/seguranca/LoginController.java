package io.github.pvictor728.loja.seguranca;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    private final LoginService service;

    public LoginController(LoginService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public TokenResposta entrar(@Valid @RequestBody Credenciais dados) {
        return service.entrar(dados);
    }
}
