package io.github.pvictor728.loja.usuario;

import io.github.pvictor728.loja.comprador.NovoComprador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NovoUsuario(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8) String senha,
        @NotBlank @Pattern(regexp = NovoComprador.FORMATO_CPF, message = NovoComprador.MENSAGEM_CPF)
        String cpfComprador) {

    // Mantém a senha fora dos logs.
    @Override
    public String toString() {
        return "NovoUsuario[email=" + email + "]";
    }
}
