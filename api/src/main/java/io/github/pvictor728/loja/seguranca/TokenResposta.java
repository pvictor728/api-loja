package io.github.pvictor728.loja.seguranca;

import java.time.Instant;

public record TokenResposta(String token, Instant expiraEm) {
}
