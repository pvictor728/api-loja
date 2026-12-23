package io.github.pvictor728.loja.demo;

import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.comprador.CompradorRepository;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.produto.ProdutoRepository;
import io.github.pvictor728.loja.usuario.NovoUsuario;
import io.github.pvictor728.loja.usuario.UsuarioService;
import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "DEMO", havingValue = "true")
public class DadosDeExemplo implements ApplicationRunner {

    static final String EMAIL = "cliente@loja.local";
    static final String CPF = "00000000000";

    private final ProdutoRepository produtos;
    private final VendedorRepository vendedores;
    private final CompradorRepository compradores;
    private final UsuarioService usuarios;
    private final String senha;

    public DadosDeExemplo(
            ProdutoRepository produtos,
            VendedorRepository vendedores,
            CompradorRepository compradores,
            UsuarioService usuarios,
            @Value("${CLIENTE_SENHA:}") String senha) {
        this.produtos = produtos;
        this.vendedores = vendedores;
        this.compradores = compradores;
        this.usuarios = usuarios;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (produtos.count() + vendedores.count() + compradores.count() > 0) {
            return;
        }
        if (senha.length() < 8) {
            throw new IllegalStateException("Com DEMO=true, defina CLIENTE_SENHA (8 caracteres ou mais)");
        }

        Vendedor mercado = vendedores.save(new Vendedor("00000000000100", "Mercado Central"));
        Vendedor papelaria = vendedores.save(new Vendedor("00000000000200", "Papelaria Avenida"));
        produtos.saveAll(List.of(
                produto("CAFE-01", "Café torrado 500 g", "18.90", mercado),
                produto("ARROZ-01", "Arroz branco 5 kg", "27.50", mercado),
                produto("AZEITE-01", "Azeite de oliva 500 ml", "39.90", mercado),
                produto("CHOC-01", "Chocolate meio amargo 90 g", "8.75", mercado),
                produto("CADERNO-01", "Caderno espiral 96 folhas", "15.90", papelaria),
                produto("CANETA-01", "Caneta esferográfica azul", "2.50", papelaria),
                produto("MOCHILA-01", "Mochila 20 litros", "129.00", papelaria),
                produto("LAPIS-01", "Lápis de cor, 12 cores", "21.40", papelaria)));
        compradores.save(new Comprador(CPF, "Cliente Exemplo", new BigDecimal("250.00")));
        usuarios.cadastrar(new NovoUsuario(EMAIL, senha, CPF));
    }

    private static Produto produto(String codigo, String nome, String preco, Vendedor vendedor) {
        return new Produto(codigo, nome, new BigDecimal(preco), vendedor);
    }
}
