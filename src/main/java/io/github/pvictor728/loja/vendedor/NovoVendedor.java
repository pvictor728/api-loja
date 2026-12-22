package io.github.pvictor728.loja.vendedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** O CNPJ pode ter letras nas 12 primeiras posições. Os dígitos verificadores ainda não são conferidos. */
public record NovoVendedor(
        @NotBlank
        @Pattern(
                regexp = "[0-9A-Z]{12}[0-9]{2}",
                message = "use 14 caracteres sem pontuação: 12 números ou letras maiúsculas e 2 números")
        String cnpj,
        @NotBlank @Size(max = 120) String nome) {
}
