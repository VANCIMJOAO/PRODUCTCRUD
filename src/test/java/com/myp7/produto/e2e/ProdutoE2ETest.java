package com.myp7.produto.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myp7.produto.dto.ProdutoRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ProdutoE2ETest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("produto_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveExecutarFluxoCompletoDeAPI() {
        String baseUrl = "http://localhost:" + port + "/api/produtos";

        // 1. Listar produtos (deve estar vazio)
        ResponseEntity<String> listaVazia = restTemplate.getForEntity(baseUrl, String.class);
        assertEquals(HttpStatus.OK, listaVazia.getStatusCode());

        // 2. Criar produto
        ProdutoRequestDTO novoProduto = new ProdutoRequestDTO();
        novoProduto.setDescricao("Produto E2E");
        novoProduto.setCodigofabricante("E2E-001");
        novoProduto.setPreco(new BigDecimal("299.99"));
        novoProduto.setEstoque(10);

        ResponseEntity<String> criado = restTemplate.postForEntity(baseUrl, novoProduto, String.class);
        assertEquals(HttpStatus.CREATED, criado.getStatusCode());
        assertNotNull(criado.getHeaders().getLocation());

        // 3. Buscar produto criado por ID
        String location = criado.getHeaders().getLocation().toString();
        ResponseEntity<String> buscado = restTemplate.getForEntity(location, String.class);
        assertEquals(HttpStatus.OK, buscado.getStatusCode());
        assertTrue(buscado.getBody().contains("Produto E2E"));

        // 4. Atualizar produto
        novoProduto.setDescricao("Produto E2E Atualizado");
        restTemplate.put(location, novoProduto);

        // 5. Verificar atualização
        ResponseEntity<String> atualizado = restTemplate.getForEntity(location, String.class);
        assertTrue(atualizado.getBody().contains("Produto E2E Atualizado"));

        // 6. Deletar produto
        restTemplate.delete(location);

        // 7. Verificar deleção
        ResponseEntity<String> deletado = restTemplate.getForEntity(location, String.class);
        assertEquals(HttpStatus.NOT_FOUND, deletado.getStatusCode());
    }
}