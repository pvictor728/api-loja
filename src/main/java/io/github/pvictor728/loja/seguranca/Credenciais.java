package io.github.pvictor728.loja.seguranca;

import jakarta.validation.constraints.NotBlank;

public record Credenciais(@NotBlank String email, @NotBlank String senha) {

    // Mantém a senha fora dos logs.
    @Override
    public String toString() {
        return "Credenciais[email=" + email + "]";
    }
}
