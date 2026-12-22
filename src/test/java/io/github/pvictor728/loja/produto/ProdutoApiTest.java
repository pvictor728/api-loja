package io.github.pvictor728.loja.produto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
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

/** Testa a API inteira, da requisição HTTP até um PostgreSQL de verdade, criado só para o teste. */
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

    @BeforeEach
    void prepararBanco() {
        repository.deleteAll();
        repository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90")));
    }

    @Test
    void cadastraProduto() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "CHA-01", "nome": "Chá verde", "preco": 9.50}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/produtos/CHA-01"));

        mvc.perform(get("/produtos/CHA-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Chá verde"))
                .andExpect(jsonPath("$.preco").value(9.50));
    }

    @Test
    void recusaCodigoRepetido() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "CAFE-01", "nome": "Outro café", "preco": 20.00}
                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigo": "X-01", "nome": "", "preco": -1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.preco").exists());
    }

    @Test
    void listaProdutosPorNome() throws Exception {
        repository.save(new Produto("ACUCAR-01", "Açúcar 1 kg", new BigDecimal("5.00")));

        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo").value("ACUCAR-01"));
    }

    @Test
    void atualizaProduto() throws Exception {
        mvc.perform(put("/produtos/CAFE-01").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Café 1 kg", "preco": 35.00}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/produtos/CAFE-01"))
                .andExpect(jsonPath("$.nome").value("Café 1 kg"))
                .andExpect(jsonPath("$.preco").value(35.00));
    }

    @Test
    void removeProduto() throws Exception {
        mvc.perform(delete("/produtos/CAFE-01")).andExpect(status().isNoContent());
        mvc.perform(get("/produtos/CAFE-01")).andExpect(status().isNotFound());
    }
}
