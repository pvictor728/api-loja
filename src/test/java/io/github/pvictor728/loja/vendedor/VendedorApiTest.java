package io.github.pvictor728.loja.vendedor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.produto.ProdutoRepository;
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
class VendedorApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    VendedorRepository repository;

    @Autowired
    ProdutoRepository produtoRepository;

    Vendedor loja;

    @BeforeEach
    void prepararBanco() {
        produtoRepository.deleteAll();
        repository.deleteAll();
        loja = repository.save(new Vendedor("00000000000100", "Loja do Centro"));
    }

    @Test
    void cadastraVendedorComCnpjAlfanumerico() throws Exception {
        mvc.perform(post("/vendedores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cnpj": "AB000000000200", "nome": "Empório São João"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/vendedores/AB000000000200"));

        mvc.perform(get("/vendedores/AB000000000200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cnpj").value("AB000000000200"))
                .andExpect(jsonPath("$.nome").value("Empório São João"));
    }

    @Test
    void recusaCnpjRepetido() throws Exception {
        mvc.perform(post("/vendedores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cnpj": "00000000000100", "nome": "Outra loja"}
                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/vendedores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cnpj": "00.000.000/0001-00", "nome": ""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cnpj").exists())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void listaVendedoresPorNome() throws Exception {
        repository.save(new Vendedor("00000000000300", "Armazém Azul"));

        mvc.perform(get("/vendedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].cnpj").value("00000000000300"));
    }

    @Test
    void atualizaVendedor() throws Exception {
        mvc.perform(put("/vendedores/00000000000100").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Loja da Praça"}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/vendedores/00000000000100"))
                .andExpect(jsonPath("$.nome").value("Loja da Praça"));
    }

    @Test
    void removeVendedor() throws Exception {
        mvc.perform(delete("/vendedores/00000000000100")).andExpect(status().isNoContent());
        mvc.perform(get("/vendedores/00000000000100")).andExpect(status().isNotFound());
    }

    @Test
    void naoRemoveVendedorComProdutos() throws Exception {
        produtoRepository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90"), loja));

        mvc.perform(delete("/vendedores/00000000000100"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Vendedor com produtos não pode ser removido"));
        mvc.perform(get("/vendedores/00000000000100")).andExpect(status().isOk());
    }

    @Test
    void listaSoOsProdutosDoVendedor() throws Exception {
        Vendedor outra = repository.save(new Vendedor("00000000000200", "Loja da Praia"));
        produtoRepository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90"), loja));
        produtoRepository.save(new Produto("ACUCAR-01", "Açúcar 1 kg", new BigDecimal("5.00"), loja));
        produtoRepository.save(new Produto("BOLA-01", "Bola", new BigDecimal("30.00"), outra));

        mvc.perform(get("/vendedores/00000000000100/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo").value("ACUCAR-01"))
                .andExpect(jsonPath("$[1].codigo").value("CAFE-01"))
                .andExpect(jsonPath("$[1].nomeVendedor").value("Loja do Centro"));
    }

    @Test
    void listaVaziaOuVendedorInexistente() throws Exception {
        mvc.perform(get("/vendedores/00000000000100/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/vendedores/99999999999999/produtos")).andExpect(status().isNotFound());
    }
}
