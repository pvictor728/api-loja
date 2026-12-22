package io.github.pvictor728.loja.usuario;

import io.github.pvictor728.loja.comprador.Comprador;
import java.math.BigDecimal;

// CPF, nome e saldo são nulos no admin.
public record UsuarioLogado(String email, Papel papel, String cpf, String nome, BigDecimal saldo) {

    static UsuarioLogado de(Usuario usuario) {
        Comprador comprador = usuario.getComprador();
        if (comprador == null) {
            return new UsuarioLogado(usuario.getEmail(), usuario.getPapel(), null, null, null);
        }
        return new UsuarioLogado(
                usuario.getEmail(),
                usuario.getPapel(),
                comprador.getCpf(),
                comprador.getNome(),
                comprador.getSaldo());
    }
}
