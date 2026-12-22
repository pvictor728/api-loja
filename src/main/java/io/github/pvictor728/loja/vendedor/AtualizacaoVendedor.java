package io.github.pvictor728.loja.vendedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizacaoVendedor(@NotBlank @Size(max = 120) String nome) {
}
