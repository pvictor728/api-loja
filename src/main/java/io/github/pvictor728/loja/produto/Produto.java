package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.vendedor.Vendedor;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;
    private String nome;
    private BigDecimal preco;

    // Nulo em produtos anteriores à V3.
    @ManyToOne(fetch = FetchType.LAZY)
    private Vendedor vendedor;

    protected Produto() {
        // exigido pelo JPA
    }

    public Produto(String codigo, String nome, BigDecimal preco, Vendedor vendedor) {
        this.codigo = codigo;
        this.nome = nome;
        this.preco = preco;
        this.vendedor = vendedor;
    }

    public void atualizar(String nome, BigDecimal preco, Vendedor vendedor) {
        this.nome = nome;
        this.preco = preco;
        this.vendedor = vendedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Vendedor getVendedor() {
        return vendedor;
    }
}
