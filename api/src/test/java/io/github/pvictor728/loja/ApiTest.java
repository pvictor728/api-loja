package io.github.pvictor728.loja;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = {
    "JWT_SECRET=segredo-usado-somente-nos-testes-automaticos",
    "ADMIN_EMAIL=" + ApiTest.ADMIN_EMAIL,
    "ADMIN_SENHA=" + ApiTest.ADMIN_SENHA
})
@AutoConfigureMockMvc
@Testcontainers
public @interface ApiTest {

    String ADMIN_EMAIL = "admin@teste.local";
    String ADMIN_SENHA = "senha-de-teste";
}
