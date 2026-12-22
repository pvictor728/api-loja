package io.github.pvictor728.loja.vendedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Aceita CNPJ alfanumérico. Não valida os dígitos verificadores.
public record NovoVendedor(
        @NotBlank @Pattern(regexp = NovoVendedor.FORMATO_CNPJ, message = NovoVendedor.MENSAGEM_CNPJ) String cnpj,
        @NotBlank @Size(max = 120) String nome) {

    public static final String FORMATO_CNPJ = "[0-9A-Z]{12}[0-9]{2}";
    public static final String MENSAGEM_CNPJ =
            "use 14 caracteres, sem pontuação";
}
