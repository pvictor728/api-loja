package io.github.pvictor728.loja.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.github.pvictor728.loja.ApiTest;
import io.github.pvictor728.loja.compra.CompraRepository;
import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.comprador.CompradorRepository;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.produto.ProdutoRepository;
import io.github.pvictor728.loja.usuario.Papel;
import io.github.pvictor728.loja.usuario.Usuario;
import io.github.pvictor728.loja.usuario.UsuarioRepository;
import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

@ApiTest
class SegurancaApiTest {

    private static final String BRUNO = "00000000001";
    private static final String ANA = "00000000002";
    private static final String SENHA = "senha-do-bruno";

    @Container
    @ServiceConnection
    static PostgreSQLContainer banco = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    JwtEncoder jwtEncoder;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    CompraRepository compraRepository;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    VendedorRepository vendedorRepository;

    @Autowired
    CompradorRepository compradorRepository;

    String admin;
    String bruno;

    @BeforeEach
    void prepararBanco() throws Exception {
        usuarioRepository.deleteAll(usuarioRepository.findAll().stream()
                .filter(usuario -> usuario.getPapel() == Papel.COMPRADOR)
                .toList());
        compraRepository.deleteAll();
        produtoRepository.deleteAll();
        vendedorRepository.deleteAll();
        compradorRepository.deleteAll();

        compradorRepository.save(new Comprador(BRUNO, "Bruno Lima", new BigDecimal("100.00")));
        compradorRepository.save(new Comprador(ANA, "Ana Costa", new BigDecimal("100.00")));
        Vendedor loja = vendedorRepository.save(new Vendedor("00000000000100", "Loja do Centro"));
        produtoRepository.save(new Produto("CAFE-01", "Café 500 g", new BigDecimal("18.90"), loja));

        admin = entrar(ApiTest.ADMIN_EMAIL, ApiTest.ADMIN_SENHA);
        cadastrarUsuario(admin, "Bruno@Teste.local", SENHA, BRUNO).andExpect(status().isCreated());
        bruno = entrar("bruno@teste.local", SENHA);
    }

    @Test
    void recusaLoginErradoComAMesmaMensagem() throws Exception {
        for (String email : List.of("bruno@teste.local", "ninguem@teste.local")) {
            login(email, "senha-errada")
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos"));
        }
        login("", "").andExpect(status().isBadRequest());
    }

    @Test
    void guardaSoOHashDaSenha() throws Exception {
        Usuario usuario = usuarioRepository.findByEmail("bruno@teste.local").orElseThrow();

        assertNotEquals(SENHA, usuario.getSenhaHash());
        assertTrue(passwordEncoder.matches(SENHA, usuario.getSenhaHash()));
    }

    @Test
    void validaCadastroDeUsuario() throws Exception {
        cadastrarUsuario(admin, "ana@teste.local", SENHA, ANA)
                .andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"email": "ana@teste.local", "papel": "COMPRADOR", "cpfComprador": "00000000002"}
                        """, JsonCompareMode.STRICT));
        cadastrarUsuario(admin, "ana@teste.local", SENHA, ANA).andExpect(status().isConflict());
        cadastrarUsuario(admin, "outra@teste.local", SENHA, ANA).andExpect(status().isConflict());
        cadastrarUsuario(admin, "x@teste.local", "curta", ANA).andExpect(status().isBadRequest());
        cadastrarUsuario(admin, "x@teste.local", SENHA, "99999999999").andExpect(status().isNotFound());

        compradorRepository.save(new Comprador("00000000003", "Caio Reis", BigDecimal.ZERO));
        cadastrarUsuario(admin, "x@teste.local", "á".repeat(37), "00000000003").andExpect(status().is(422));
        cadastrarUsuario(bruno, "x@teste.local", SENHA, "00000000003").andExpect(status().isForbidden());

        mvc.perform(com(admin, delete("/compradores/" + ANA)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Comprador com usuário não pode ser removido"));
    }

    @Test
    void deixaRotasPublicasAbertas() throws Exception {
        for (String rota : List.of("/produtos", "/produtos/CAFE-01", "/vendedores/00000000000100/produtos")) {
            mvc.perform(get(rota)).andExpect(status().isOk());
        }
    }

    @Test
    void abreADocumentacaoSemLogin() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/compras'].post").exists())
                .andExpect(jsonPath("$.components.securitySchemes.token.scheme").value("bearer"));
    }

    @Test
    void exigeLoginNasOutrasRotas() throws Exception {
        for (String rota : List.of(
                "/compradores", "/compradores/" + BRUNO, "/compradores/" + BRUNO + "/compras", "/compras/1",
                "/vendedores", "/vendedores/00000000000100", "/usuarios/eu", "/rota-que-nao-existe")) {
            mvc.perform(get(rota))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Login necessário"));
        }
        comprar(null, BRUNO).andExpect(status().isUnauthorized());
        mvc.perform(delete("/produtos/CAFE-01")).andExpect(status().isUnauthorized());
    }

    @Test
    void recusaTokenAdulteradoOuVencido() throws Exception {
        String[] partes = bruno.split("\\.");
        String deOutro = partes[0] + "." + admin.split("\\.")[1] + "." + partes[2];
        Instant agora = Instant.now();
        String vencido = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .subject("bruno@teste.local")
                        .issuedAt(agora.minusSeconds(7200))
                        .expiresAt(agora.minusSeconds(3600))
                        .claim("papel", "ADMIN")
                        .build())).getTokenValue();

        for (String token : List.of(deOutro, vencido, "qualquer-coisa")) {
            mvc.perform(com(token, get("/compradores")))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Token inválido ou vencido"));
        }
    }

    @Test
    void compradorVeSoOsPropriosDados() throws Exception {
        String compraDoBruno = comprar(bruno, BRUNO)
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        String compraDaAna = comprar(admin, ANA)
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");

        for (String rota : List.of("/compradores/" + BRUNO, "/compradores/" + BRUNO + "/compras", compraDoBruno)) {
            mvc.perform(com(bruno, get(rota))).andExpect(status().isOk());
        }
        for (String rota : List.of(
                "/compradores/" + ANA, "/compradores/" + ANA + "/compras", compraDaAna,
                "/compradores", "/vendedores")) {
            mvc.perform(com(bruno, get(rota)))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Acesso negado"));
            mvc.perform(com(admin, get(rota))).andExpect(status().isOk());
        }

        comprar(bruno, ANA).andExpect(status().isForbidden());
        assertEquals(2, compraRepository.count());
    }

    @Test
    void devolveOsDadosDeQuemEntrou() throws Exception {
        comprar(bruno, BRUNO).andExpect(status().isCreated());

        mvc.perform(com(bruno, get("/usuarios/eu")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"email": "bruno@teste.local", "papel": "COMPRADOR", "cpf": "00000000001",
                         "nome": "Bruno Lima", "saldo": 81.10}
                        """, JsonCompareMode.STRICT));
        mvc.perform(com(admin, get("/usuarios/eu")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"email": "admin@teste.local", "papel": "ADMIN", "cpf": null, "nome": null, "saldo": null}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void soAdminCadastraProduto() throws Exception {
        String produto = """
                {"codigo": "CHA-01", "nome": "Chá verde", "preco": 9.50, "cnpjVendedor": "00000000000100"}
                """;

        mvc.perform(com(bruno, post("/produtos").contentType(MediaType.APPLICATION_JSON).content(produto)))
                .andExpect(status().isForbidden());
        mvc.perform(com(admin, post("/produtos").contentType(MediaType.APPLICATION_JSON).content(produto)))
                .andExpect(status().isCreated());
    }

    private ResultActions login(String email, String senha) throws Exception {
        return mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "%s", "senha": "%s"}
                """.formatted(email, senha)));
    }

    private String entrar(String email, String senha) throws Exception {
        String resposta = login(email, senha)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiraEm").exists())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    private ResultActions cadastrarUsuario(String token, String email, String senha, String cpf) throws Exception {
        return mvc.perform(com(token, post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "%s", "senha": "%s", "cpfComprador": "%s"}
                """.formatted(email, senha, cpf))));
    }

    private ResultActions comprar(String token, String cpf) throws Exception {
        MockHttpServletRequestBuilder pedido = post("/compras").contentType(MediaType.APPLICATION_JSON).content("""
                {"cpfComprador": "%s", "cnpjVendedor": "00000000000100", "formaPagamento": "PIX",
                 "itens": [{"codigoProduto": "CAFE-01", "quantidade": 1}]}
                """.formatted(cpf));
        return mvc.perform(token == null ? pedido : com(token, pedido));
    }

    private static MockHttpServletRequestBuilder com(String token, MockHttpServletRequestBuilder pedido) {
        return pedido.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
