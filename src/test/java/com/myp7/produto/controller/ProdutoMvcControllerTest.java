package com.myp7.produto.controller;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

@WebMvcTest(ProdutoMvcController.class)
class ProdutoMvcControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProdutoService produtoService;

    @Test
    void deveExibirPaginaDeListagem() throws Exception {
        // Arrange
        Produto produto = new Produto("Produto Teste", "TEST-001", new BigDecimal("100.00"), 5);
        when(produtoService.listarTodos()).thenReturn(Arrays.asList(produto));

        // Act & Assert
        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(view().name("produtos/list"))
                .andExpect(model().attributeExists("produtos"))
                .andExpect(model().attribute("produtos", hasSize(1)));
    }

    @Test
    void deveExibirPaginaDeListagemComFiltro() throws Exception {
        // Arrange
        Produto produto = new Produto("Notebook", "NB-001", new BigDecimal("2000.00"), 3);
        when(produtoService.buscarPorDescricao("notebook")).thenReturn(Arrays.asList(produto));

        // Act & Assert
        mockMvc.perform(get("/produtos").param("descricao", "notebook"))
                .andExpect(status().isOk())
                .andExpect(view().name("produtos/list"))
                .andExpect(model().attribute("descricaoFiltro", is("notebook")))
                .andExpect(model().attribute("produtos", hasSize(1)));
    }

    @Test
    void deveExibirFormularioDeCriacao() throws Exception {
        mockMvc.perform(get("/produtos/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("produtos/form"))
                .andExpect(model().attributeExists("produto"));
    }

    @Test
    void deveCriarProdutoComSucesso() throws Exception {
        // Arrange
        Produto produto = new Produto("Produto Novo", "PN-001", new BigDecimal("150.00"), 8);
        when(produtoService.criar(any(Produto.class))).thenReturn(produto);

        // Act & Assert
        mockMvc.perform(post("/produtos")
                .param("descricao", "Produto Novo")
                .param("codigofabricante", "PN-001")
                .param("preco", "150.00")
                .param("estoque", "8"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/produtos"))
                .andExpect(flash().attribute("sucesso", "Produto criado com sucesso!"));

        verify(produtoService).criar(any(Produto.class));
    }

    @Test
    void deveExibirErrosDeValidacao() throws Exception {
        mockMvc.perform(post("/produtos")
                .param("descricao", "") // Campo obrigatório vazio
                .param("preco", "-10") // Valor negativo
                .param("estoque", "-1")) // Valor negativo
                .andExpect(status().isOk())
                .andExpect(view().name("produtos/form"))
                .andExpect(model().hasErrors());
    }

    @Test
    void deveExibirFormularioDeEdicao() throws Exception {
        // Arrange
        Produto produto = new Produto("Produto Existente", "PE-001", new BigDecimal("200.00"), 5);
        produto.setId(1L);
        when(produtoService.buscarPorId(1L)).thenReturn(Optional.of(produto));

        // Act & Assert
        mockMvc.perform(get("/produtos/1/editar"))
                .andExpect(status().isOk())
                .andExpect(view().name("produtos/form"))
                .andExpect(model().attribute("produto", is(produto)));
    }

    @Test
    void deveRedirecionarQuandoProdutoNaoEncontradoParaEdicao() throws Exception {
        // Arrange
        when(produtoService.buscarPorId(99L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/produtos/99/editar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/produtos"))
                .andExpect(flash().attribute("erro", "Produto não encontrado!"));
    }

    @Test
    void deveDeletarProdutoComSucesso() throws Exception {
        // Arrange
        doNothing().when(produtoService).deletar(1L);

        // Act & Assert
        mockMvc.perform(get("/produtos/1/deletar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/produtos"))
                .andExpect(flash().attribute("sucesso", "Produto deletado com sucesso!"));

        verify(produtoService).deletar(1L);
    }
}