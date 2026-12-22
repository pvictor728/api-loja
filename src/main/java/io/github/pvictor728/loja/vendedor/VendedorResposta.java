package io.github.pvictor728.loja.vendedor;

public record VendedorResposta(String cnpj, String nome) {

    static VendedorResposta de(Vendedor vendedor) {
        return new VendedorResposta(vendedor.getCnpj(), vendedor.getNome());
    }
}
