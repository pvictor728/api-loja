package io.github.pvictor728.loja.comprador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizacaoComprador(@NotBlank @Size(max = 120) String nome) {
}
