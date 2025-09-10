package com.myp7.produto.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myp7.produto.dto.ProdutoEmbalagemDTO;
import com.myp7.produto.dto.ProdutoRequestDTO;
import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import com.myp7.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
class ProdutoRestControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        produtoRepository.deleteAll();
    }

    @Test
    void deveListarTodosOsProdutos() throws Exception {
        // Arrange
        criarProdutoTeste();

        // Act & Assert
        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].descricao", is("Produto Teste")))
                .andExpect(jsonPath("$.content[0].codigofabricante", is("TEST-001")))
                .andExpect(jsonPath("$.content[0].embalagens", hasSize(2)));
    }

    @Test
    void deveBuscarProdutoPorId() throws Exception {
        // Arrange
        Produto produto = criarProdutoTeste();

        // Act & Assert
        mockMvc.perform(get("/api/produtos/{id}", produto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(produto.getId().intValue())))
                .andExpect(jsonPath("$.descricao", is("Produto Teste")))
                .andExpect(jsonPath("$.embalagens", hasSize(2)))
                .andExpect(jsonPath("$.embalagens[0].tipoembalagem", is("Caixa")));
    }

    @Test
    void deveRetornar404ParaProdutoInexistente() throws Exception {
        mockMvc.perform(get("/api/produtos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoProdutoComEmbalagens() throws Exception {
        // Arrange
        ProdutoRequestDTO produtoDTO = new ProdutoRequestDTO();
        produtoDTO.setDescricao("Novo Produto");
        produtoDTO.setCodigofabricante("NOVO-001");
        produtoDTO.setPreco(new BigDecimal("299.99"));
        produtoDTO.setEstoque(15);
        
        ProdutoEmbalagemDTO embalagem1 = new ProdutoEmbalagemDTO("Caixa Premium", "1");
        ProdutoEmbalagemDTO embalagem2 = new ProdutoEmbalagemDTO("Manual", "1");
        produtoDTO.setEmbalagens(Arrays.asList(embalagem1, embalagem2));

        // Act & Assert
        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produtoDTO)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.descricao", is("Novo Produto")))
                .andExpect(jsonPath("$.codigofabricante", is("NOVO-001")))
                .andExpect(jsonPath("$.embalagens", hasSize(2)))
                .andExpect(jsonPath("$.embalagens[0].tipoembalagem", is("Caixa Premium")));

        // Verificar se foi salvo no banco
        List<Produto> produtos = produtoRepository.findAll();
        assertEquals(1, produtos.size());
        assertEquals("Novo Produto", produtos.get(0).getDescricao());
        assertEquals(2, produtos.get(0).getEmbalagens().size());
    }

    @Test
    void deveValidarDadosObrigatorios() throws Exception {
        // Arrange
        ProdutoRequestDTO produtoInvalido = new ProdutoRequestDTO();
        // Deixando campos obrigatórios vazios

        // Act & Assert
        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produtoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Dados inválidos")))
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void deveAtualizarProdutoExistente() throws Exception {
        // Arrange
        Produto produto = criarProdutoTeste();
        
        ProdutoRequestDTO produtoAtualizado = new ProdutoRequestDTO();
        produtoAtualizado.setDescricao("Produto Atualizado");
        produtoAtualizado.setCodigofabricante("UPD-001");
        produtoAtualizado.setPreco(new BigDecimal("399.99"));
        produtoAtualizado.setEstoque(20);
        
        ProdutoEmbalagemDTO novaEmbalagem = new ProdutoEmbalagemDTO("Nova Embalagem", "1");
        produtoAtualizado.setEmbalagens(Arrays.asList(novaEmbalagem));

        // Act & Assert
        mockMvc.perform(put("/api/produtos/{id}", produto.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produtoAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao", is("Produto Atualizado")))
                .andExpect(jsonPath("$.codigofabricante", is("UPD-001")))
                .andExpect(jsonPath("$.embalagens", hasSize(1)))
                .andExpect(jsonPath("$.embalagens[0].tipoembalagem", is("Nova Embalagem")));
    }

    @Test
    void deveDeletarProdutoExistente() throws Exception {
        // Arrange
        Produto produto = criarProdutoTeste();

        // Act & Assert
        mockMvc.perform(delete("/api/produtos/{id}", produto.getId()))
                .andExpect(status().isNoContent());

        // Verificar se foi deletado
        assertEquals(0, produtoRepository.count());
    }

    @Test
    void deveBuscarComFiltroDeDescricao() throws Exception {
        // Arrange
        criarProdutoTeste();
        criarProdutoTeste("Outro Produto", "OUT-001");

        // Act & Assert
        mockMvc.perform(get("/api/produtos")
                .param("descricao", "Teste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].descricao", is("Produto Teste")));
    }

    @Test
    void deveImplementarPaginacao() throws Exception {
        // Arrange
        for (int i = 0; i < 15; i++) {
            criarProdutoTeste("Produto " + i, "TEST-" + i);
        }

        // Act & Assert
        mockMvc.perform(get("/api/produtos")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.totalElements", is(15)))
                .andExpect(jsonPath("$.totalPages", is(2)));
    }

    private Produto criarProdutoTeste() {
        return criarProdutoTeste("Produto Teste", "TEST-001");
    }

    private Produto criarProdutoTeste(String descricao, String codigo) {
        Produto produto = new Produto(descricao, codigo, new BigDecimal("199.99"), 10);
        produto.adicionarEmbalagem(new ProdutoEmbalagem("Caixa", "1"));
        produto.adicionarEmbalagem(new ProdutoEmbalagem("Manual", "1"));
        return produtoRepository.save(produto);
    }
}