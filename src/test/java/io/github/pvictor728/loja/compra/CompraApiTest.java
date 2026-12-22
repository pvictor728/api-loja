package io.github.pvictor728.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.loja.ApiTest;
import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.comprador.CompradorRepository;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.produto.ProdutoRepository;
import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

@ApiTest
@WithMockUser(roles = "ADMIN")
class CompraApiTest {

    private static final String DOIS_CAFES = "{\"codigoProduto\": \"CAFE-01\", \"quantidade\": 2}";

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    CompraRepository compraRepository;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    VendedorRepository vendedorRepository;

    @Autowired
    CompradorRepository compradorRepository;

    @BeforeEach
    void prepararBanco() {
        compraRepository.deleteAll();
        produtoRepository.deleteAll();
        vendedorRepository.deleteAll();
        compradorRepository.deleteAll();

        compradorRepository.save(new Comprador("00000000001", "Bruno Lima", new BigDecimal("100.00")));
        Vendedor loja = vendedorRepository.save(new Vendedor("00000000000100", "Loja do Centro"));
        Vendedor outra = vendedorRepository.save(new Vendedor("00000000000200", "Loja da Praia"));
        produtoRepository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90"), loja));
        produtoRepository.save(new Produto("CESTA-01", "Cesta", new BigDecimal("60.00"), loja));
        produtoRepository.save(new Produto("BOLA-01", "Bola", new BigDecimal("30.00"), outra));
    }

    @ParameterizedTest
    @CsvSource({
        "PIX, 0, 37.80, PAGA, 62.20, 37.80",
        "BOLETO, 3.00, 40.80, PAGA, 59.20, 37.80",
        "DEBITO, 0.76, 38.56, PAGA, 61.44, 37.80",
        "CREDITO, 0.76, 38.56, PENDENTE, 100.00, 0"
    })
    void compra(
            String forma, double taxa, double total, String situacao, String saldoComprador, String saldoVendedor)
            throws Exception {
        LocalDate vencimento = forma.equals("BOLETO") ? LocalDate.now() : null;

        String local = comprar(forma, vencimento, DOIS_CAFES)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(local))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorProdutos").value(37.80))
                .andExpect(jsonPath("$.taxa").value(taxa))
                .andExpect(jsonPath("$.total").value(total))
                .andExpect(jsonPath("$.status").value(situacao))
                .andExpect(jsonPath("$.itens[0].codigoProduto").value("CAFE-01"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2));
        conferirSaldos(saldoComprador, saldoVendedor);
    }

    @Test
    void recusaSaldoInsuficiente() throws Exception {
        comprar("PIX", null, "{\"codigoProduto\": \"CESTA-01\", \"quantidade\": 2}")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("Saldo insuficiente"));

        conferirSaldos("100.00", "0");
        assertEquals(0, compraRepository.count());
    }

    @Test
    void recusaBoletoSemVencimentoOuVencido() throws Exception {
        comprar("BOLETO", null, DOIS_CAFES).andExpect(status().is(422));
        comprar("BOLETO", LocalDate.now().minusDays(1), DOIS_CAFES).andExpect(status().is(422));
        comprar("PIX", LocalDate.now(), DOIS_CAFES).andExpect(status().is(422));
    }

    @Test
    void recusaProdutoDeOutroVendedorRepetidoOuInexistente() throws Exception {
        comprar("PIX", null, "{\"codigoProduto\": \"BOLA-01\", \"quantidade\": 1}").andExpect(status().is(422));
        comprar("PIX", null, DOIS_CAFES + "," + DOIS_CAFES).andExpect(status().is(422));
        comprar("PIX", null, "{\"codigoProduto\": \"NADA\", \"quantidade\": 1}").andExpect(status().isNotFound());
        conferirSaldos("100.00", "0");
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        comprar("PIX", null, "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.itens").exists());
        comprar("PIX", null, "{\"codigoProduto\": \"CAFE-01\", \"quantidade\": 0}")
                .andExpect(status().isBadRequest());
        comprar("CHEQUE", null, DOIS_CAFES)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Valor inválido: CHEQUE. Use um destes: [PIX, BOLETO, DEBITO, CREDITO]"));
        mvc.perform(post("/compras").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("JSON inválido"));
    }

    @Test
    void mantemPrecoDaCompraDepoisDeAlterarProduto() throws Exception {
        comprar("PIX", null, DOIS_CAFES).andExpect(status().isCreated());
        mvc.perform(put("/produtos/CAFE-01").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Café 500 g", "preco": 25.00, "cnpjVendedor": "00000000000100"}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/compradores/00000000001/compras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].itens[0].precoUnitario").value(18.90))
                .andExpect(jsonPath("$[0].total").value(37.80));
        mvc.perform(get("/compradores/99999999999/compras")).andExpect(status().isNotFound());
    }

    @Test
    void naoRemoveQuemTemCompra() throws Exception {
        comprar("PIX", null, DOIS_CAFES).andExpect(status().isCreated());
        // Sem produtos, só a venda impede a remoção do vendedor.
        Vendedor outra = vendedorRepository.findByCnpj("00000000000200").orElseThrow();
        for (String codigo : List.of("CAFE-01", "CESTA-01")) {
            Produto produto = produtoRepository.findByCodigo(codigo).orElseThrow();
            produto.atualizar(produto.getNome(), produto.getPreco(), outra);
            produtoRepository.save(produto);
        }

        mvc.perform(delete("/produtos/CAFE-01"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Produto com vendas não pode ser removido"));
        mvc.perform(delete("/vendedores/00000000000100"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Vendedor com vendas não pode ser removido"));
        mvc.perform(delete("/compradores/00000000001"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Comprador com compras não pode ser removido"));
    }

    @Test
    void comprasSimultaneasNaoGastamOMesmoSaldo() throws Exception {
        CyclicBarrier largada = new CyclicBarrier(2);
        Callable<Integer> compra = () -> {
            largada.await();
            return comprar("PIX", null, "{\"codigoProduto\": \"CESTA-01\", \"quantidade\": 1}")
                    .andReturn().getResponse().getStatus();
        };

        List<Integer> respostas = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            for (Future<Integer> resposta : executor.invokeAll(List.of(compra, compra))) {
                respostas.add(resposta.get());
            }
        }

        respostas.sort(null);
        assertEquals(List.of(201, 422), respostas);
        conferirSaldos("40.00", "60.00");
    }

    private ResultActions comprar(String forma, LocalDate vencimento, String itens) throws Exception {
        String data = vencimento == null ? "null" : "\"" + vencimento + "\"";
        return mvc.perform(post("/compras").contentType(MediaType.APPLICATION_JSON).content("""
                {"cpfComprador": "00000000001", "cnpjVendedor": "00000000000100",
                 "formaPagamento": "%s", "vencimentoBoleto": %s, "itens": [%s]}
                """.formatted(forma, data, itens))
                .with(jwt().jwt(token -> token.claim("cpf", "00000000001"))
                        .authorities(new SimpleGrantedAuthority("ROLE_COMPRADOR"))));
    }

    private void conferirSaldos(String comprador, String vendedor) {
        BigDecimal saldoComprador = compradorRepository.findByCpf("00000000001").orElseThrow().getSaldo();
        BigDecimal saldoVendedor = vendedorRepository.findByCnpj("00000000000100").orElseThrow().getSaldo();
        assertEquals(0, new BigDecimal(comprador).compareTo(saldoComprador), "saldo do comprador");
        assertEquals(0, new BigDecimal(vendedor).compareTo(saldoVendedor), "saldo do vendedor");
    }
}
