package io.github.pvictor728.loja.comprador;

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

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CompradorApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    CompradorRepository repository;

    @BeforeEach
    void prepararBanco() {
        repository.deleteAll();
        repository.save(new Comprador("00000000001", "Bruno Lima", new BigDecimal("100.00")));
    }

    @Test
    void cadastraComprador() throws Exception {
        mvc.perform(post("/compradores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cpf": "00000000002", "nome": "Ana Conceição", "saldo": 50.00}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/compradores/00000000002"));

        mvc.perform(get("/compradores/00000000002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value("00000000002"))
                .andExpect(jsonPath("$.nome").value("Ana Conceição"))
                .andExpect(jsonPath("$.saldo").value(50.00));
    }

    @Test
    void recusaCpfRepetido() throws Exception {
        mvc.perform(post("/compradores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cpf": "00000000001", "nome": "Carla Souza", "saldo": 0}
                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/compradores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cpf": "000.000.000-01", "nome": "", "saldo": -1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cpf").exists())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.saldo").exists());
    }

    @Test
    void listaCompradoresPorNome() throws Exception {
        repository.save(new Comprador("00000000003", "Ana Costa", new BigDecimal("100.00")));

        mvc.perform(get("/compradores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].cpf").value("00000000003"));
    }

    @Test
    void atualizaComprador() throws Exception {
        mvc.perform(put("/compradores/00000000001").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Bruno Lima Silva"}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/compradores/00000000001"))
                .andExpect(jsonPath("$.nome").value("Bruno Lima Silva"))
                .andExpect(jsonPath("$.saldo").value(100.00));
    }

    @Test
    void removeComprador() throws Exception {
        mvc.perform(delete("/compradores/00000000001")).andExpect(status().isNoContent());
        mvc.perform(get("/compradores/00000000001")).andExpect(status().isNotFound());
    }
}
