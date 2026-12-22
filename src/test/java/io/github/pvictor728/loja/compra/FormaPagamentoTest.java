package io.github.pvictor728.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormaPagamentoTest {

    @ParameterizedTest
    @CsvSource({
        "PIX, 37.80, 0.00",
        "BOLETO, 37.80, 3.00",
        "DEBITO, 37.80, 0.76",
        "CREDITO, 37.80, 0.76",
        "DEBITO, 10.25, 0.21"
    })
    void calculaTaxa(FormaPagamento forma, BigDecimal valorProdutos, BigDecimal taxa) {
        assertEquals(taxa, forma.calcularTaxa(valorProdutos));
    }
}
