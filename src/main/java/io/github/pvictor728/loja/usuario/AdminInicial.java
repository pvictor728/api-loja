package io.github.pvictor728.loja.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminInicial implements ApplicationRunner {

    private final UsuarioService service;
    private final String email;
    private final String senha;

    public AdminInicial(
            UsuarioService service, @Value("${ADMIN_EMAIL}") String email, @Value("${ADMIN_SENHA}") String senha) {
        if (email.isBlank() || senha.length() < 8) {
            throw new IllegalStateException("Defina ADMIN_EMAIL e ADMIN_SENHA (8 caracteres ou mais)");
        }
        this.service = service;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        service.criarAdminSeNaoHouver(email, senha);
    }
}
