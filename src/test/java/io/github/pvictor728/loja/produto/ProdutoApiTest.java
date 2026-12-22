package io.github.pvictor728.loja.produto;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProdutoApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    ProdutoRepository repository;

    @Autowired
    VendedorRepository vendedorRepository;

    Vendedor loja;

    @BeforeEach
    void prepararBanco() {
        repository.deleteAll();
        vendedorRepository.deleteAll();
        loja = vendedorRepository.save(new Vendedor("00000000000100", "Loja do Centro"));
        repository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90"), loja));
    }

    @Test
    void cadastraProduto() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "CHA-01", "nome": "Chá verde", "preco": 9.50, "cnpjVendedor": "00000000000100"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/produtos/CHA-01"));

        mvc.perform(get("/produtos/CHA-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Chá verde"))
                .andExpect(jsonPath("$.preco").value(9.50))
                .andExpect(jsonPath("$.cnpjVendedor").value("00000000000100"))
                .andExpect(jsonPath("$.nomeVendedor").value("Loja do Centro"));
    }

    @Test
    void recusaCodigoRepetido() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "CAFE-01", "nome": "Outro café", "preco": 20.00, "cnpjVendedor": "00000000000100"}
                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "X-01", "nome": "", "preco": -1, "cnpjVendedor": "123"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.preco").exists())
                .andExpect(jsonPath("$.campos.cnpjVendedor").exists());
    }

    @Test
    void listaProdutosPorNome() throws Exception {
        repository.save(new Produto("ACUCAR-01", "Açúcar 1 kg", new BigDecimal("5.00"), loja));

        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo").value("ACUCAR-01"));
    }

    @Test
    void buscaProdutosPorParteDoNome() throws Exception {
        repository.save(new Produto("ACUCAR-01", "Açúcar 1 kg", new BigDecimal("5.00"), loja));

        for (String busca : List.of("caf", "CAFÉ", "500")) {
            mvc.perform(get("/produtos").param("nome", busca))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].codigo").value("CAFE-01"));
        }
        for (String busca : List.of("arroz", "%")) {
            mvc.perform(get("/produtos").param("nome", busca))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Test
    void atualizaProduto() throws Exception {
        vendedorRepository.save(new Vendedor("00000000000200", "Loja da Praia"));

        mvc.perform(put("/produtos/CAFE-01").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Café 1 kg", "preco": 35.00, "cnpjVendedor": "00000000000200"}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/produtos/CAFE-01"))
                .andExpect(jsonPath("$.nome").value("Café 1 kg"))
                .andExpect(jsonPath("$.preco").value(35.00))
                .andExpect(jsonPath("$.cnpjVendedor").value("00000000000200"));
    }

    @Test
    void removeProduto() throws Exception {
        mvc.perform(delete("/produtos/CAFE-01")).andExpect(status().isNoContent());
        mvc.perform(get("/produtos/CAFE-01")).andExpect(status().isNotFound());
    }

    @Test
    void recusaVendedorInexistente() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "CHA-01", "nome": "Chá verde", "preco": 9.50, "cnpjVendedor": "99999999999999"}
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Vendedor 99999999999999 não encontrado"));
    }

    @Test
    void listaProdutoAntigoSemVendedor() throws Exception {
        repository.save(new Produto("ANTIGO-01", "Achocolatado", new BigDecimal("7.00"), null));

        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo").value("ANTIGO-01"))
                .andExpect(jsonPath("$[0].cnpjVendedor").value(nullValue()))
                .andExpect(jsonPath("$[1].nomeVendedor").value("Loja do Centro"));
    }
}
