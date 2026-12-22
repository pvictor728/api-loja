package io.github.pvictor728.loja.compra;

import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.vendedor.Vendedor;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Comprador comprador;

    @ManyToOne(fetch = FetchType.LAZY)
    private Vendedor vendedor;

    @Enumerated(EnumType.STRING)
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    private StatusCompra status;

    private BigDecimal valorProdutos = BigDecimal.ZERO;
    private BigDecimal taxa;
    private BigDecimal total;
    private LocalDate vencimentoBoleto;
    private Instant criadaEm;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<ItemCompra> itens = new ArrayList<>();

    protected Compra() {
        // exigido pelo JPA
    }

    public Compra(
            Comprador comprador, Vendedor vendedor, FormaPagamento formaPagamento, LocalDate vencimentoBoleto) {
        this.comprador = comprador;
        this.vendedor = vendedor;
        this.formaPagamento = formaPagamento;
        this.vencimentoBoleto = vencimentoBoleto;
        this.criadaEm = Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public void adicionar(Produto produto, int quantidade) {
        ItemCompra item = new ItemCompra(this, produto, quantidade);
        itens.add(item);
        valorProdutos = valorProdutos.add(item.getSubtotal());
    }

    public void finalizar() {
        taxa = formaPagamento.calcularTaxa(valorProdutos);
        total = valorProdutos.add(taxa);
        if (formaPagamento.pagaNaHora()) {
            comprador.debitar(total);
            vendedor.creditar(valorProdutos);
            status = StatusCompra.PAGA;
        } else {
            status = StatusCompra.PENDENTE;
        }
    }

    public Long getId() {
        return id;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public Vendedor getVendedor() {
        return vendedor;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public StatusCompra getStatus() {
        return status;
    }

    public BigDecimal getValorProdutos() {
        return valorProdutos;
    }

    public BigDecimal getTaxa() {
        return taxa;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDate getVencimentoBoleto() {
        return vencimentoBoleto;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public List<ItemCompra> getItens() {
        return itens;
    }
}
