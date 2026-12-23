package io.github.pvictor728.loja.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.github.pvictor728.loja.ApiTest;
import io.github.pvictor728.loja.comprador.CompradorRepository;
import io.github.pvictor728.loja.compra.CompraRepository;
import io.github.pvictor728.loja.produto.ProdutoRepository;
import io.github.pvictor728.loja.usuario.UsuarioRepository;
import io.github.pvictor728.loja.vendedor.VendedorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

@ApiTest
@TestPropertySource(properties = {"DEMO=true", "CLIENTE_SENHA=senha-do-cliente"})
class DadosDeExemploTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    DadosDeExemplo dadosDeExemplo;

    @Autowired
    CompraRepository compraRepository;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    VendedorRepository vendedorRepository;

    @Autowired
    CompradorRepository compradorRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    void preencheSoBancoVazio() throws Exception {
        mvc.perform(get("/produtos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
        assertEquals(2, vendedorRepository.count());

        String login = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "cliente@loja.local", "senha": "senha-do-cliente"}
                        """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/compras")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + JsonPath.read(login, "$.token"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cpfComprador": "00000000000", "cnpjVendedor": "00000000000100",
                                 "formaPagamento": "PIX", "itens": [{"codigoProduto": "CAFE-01", "quantidade": 1}]}
                                """))
                .andExpect(status().isCreated());

        // Basta um registro para o banco não ser mais considerado vazio.
        compraRepository.deleteAll();
        produtoRepository.deleteAll();
        vendedorRepository.deleteAll();
        dadosDeExemplo.run(null);

        assertEquals(0, produtoRepository.count());
        assertEquals(0, vendedorRepository.count());
        assertEquals(1, compradorRepository.count());
        assertEquals(2, usuarioRepository.count());
    }
}
