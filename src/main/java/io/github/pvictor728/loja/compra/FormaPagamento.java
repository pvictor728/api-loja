package io.github.pvictor728.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum FormaPagamento {
    PIX("0", "0"),
    BOLETO("3.00", "0"),
    DEBITO("0", "0.02"),
    CREDITO("0", "0.02");

    private final BigDecimal taxaFixa;
    private final BigDecimal taxaPercentual;

    FormaPagamento(String taxaFixa, String taxaPercentual) {
        this.taxaFixa = new BigDecimal(taxaFixa);
        this.taxaPercentual = new BigDecimal(taxaPercentual);
    }

    public BigDecimal calcularTaxa(BigDecimal valorProdutos) {
        return valorProdutos.multiply(taxaPercentual).add(taxaFixa).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean pagaNaHora() {
        return this != CREDITO;
    }
}
