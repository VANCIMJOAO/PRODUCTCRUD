package com.myp7.produto;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.repository.ProdutoRepository;
import com.myp7.produto.service.ProdutoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Produto produto;

    @BeforeEach
    void setUp() {
        produto = new Produto("Notebook Test", new BigDecimal("2500.00"), 10);
        produto.setId(1L);
    }

    @Test
    void deveCriarProdutoComSucesso() {
        // Arrange
        when(produtoRepository.existsByDescricaoIgnoreCase(anyString())).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);

        // Act
        Produto resultado = produtoService.criar(produto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Notebook Test", resultado.getDescricao());
        verify(produtoRepository).save(produto);
    }

    @Test
    void naoDeveCriarProdutoComDescricaoDuplicada() {
        // Arrange
        when(produtoRepository.existsByDescricaoIgnoreCase(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> produtoService.criar(produto));
        verify(produtoRepository, never()).save(any());
    }

    @Test
    void deveListarTodosOsProdutos() {
        // Arrange
        List<Produto> produtos = Arrays.asList(produto);
        when(produtoRepository.findAll()).thenReturn(produtos);

        // Act
        List<Produto> resultado = produtoService.listarTodos();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Notebook Test", resultado.get(0).getDescricao());
    }

    @Test
    void deveBuscarProdutoPorId() {
        // Arrange
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        // Act
        Optional<Produto> resultado = produtoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Notebook Test", resultado.get().getDescricao());
    }
}