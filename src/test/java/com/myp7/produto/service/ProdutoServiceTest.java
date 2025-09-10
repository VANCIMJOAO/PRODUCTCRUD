package com.myp7.produto.service;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import com.myp7.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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
        produto = new Produto("Notebook Test", "TEST-001", new BigDecimal("2500.00"), 10);
        produto.setId(1L);
        
        ProdutoEmbalagem embalagem1 = new ProdutoEmbalagem("Caixa Original", "1");
        ProdutoEmbalagem embalagem2 = new ProdutoEmbalagem("Embalagem Proteção", "1");
        produto.adicionarEmbalagem(embalagem1);
        produto.adicionarEmbalagem(embalagem2);
    }

    @Test
    void deveCriarProdutoComSucesso() {
        // Arrange
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);

        // Act
        Produto resultado = produtoService.criar(produto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Notebook Test", resultado.getDescricao());
        assertEquals("TEST-001", resultado.getCodigofabricante());
        assertEquals(2, resultado.getEmbalagens().size());
        verify(produtoRepository).save(produto);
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
        verify(produtoRepository).findAll();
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
        assertEquals(2, resultado.get().getEmbalagens().size());
        verify(produtoRepository).findById(1L);
    }

    @Test
    void deveRetornarVazioQuandoProdutoNaoExistir() {
        // Arrange
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Produto> resultado = produtoService.buscarPorId(99L);

        // Assert
        assertFalse(resultado.isPresent());
        verify(produtoRepository).findById(99L);
    }

    @Test
    void deveBuscarPorDescricaoComFiltro() {
        // Arrange
        List<Produto> produtos = Arrays.asList(produto);
        when(produtoRepository.findByDescricaoContainingIgnoreCase("notebook"))
            .thenReturn(produtos);

        // Act
        List<Produto> resultado = produtoService.buscarPorDescricao("notebook");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Notebook Test", resultado.get(0).getDescricao());
        verify(produtoRepository).findByDescricaoContainingIgnoreCase("notebook");
    }

    @Test
    void deveBuscarTodosQuandoDescricaoVazia() {
        // Arrange
        List<Produto> produtos = Arrays.asList(produto);
        when(produtoRepository.findAll()).thenReturn(produtos);

        // Act
        List<Produto> resultado = produtoService.buscarPorDescricao("");

        // Assert
        assertEquals(1, resultado.size());
        verify(produtoRepository).findAll();
        verify(produtoRepository, never()).findByDescricaoContainingIgnoreCase(anyString());
    }

    @Test
    void deveAtualizarProdutoExistente() {
        // Arrange
        Produto produtoAtualizado = new Produto("Notebook Atualizado", "TEST-002", 
                                              new BigDecimal("3000.00"), 15);
        
        // Mock para findById retornar o produto original
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        
        // Mock para save retornar o produto após modificação
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto produtoSalvo = invocation.getArgument(0);
            return produtoSalvo; // Retorna o produto já modificado
        });

        // Act
        Produto resultado = produtoService.atualizar(1L, produtoAtualizado);

        // Assert
        assertEquals("Notebook Atualizado", resultado.getDescricao());
        assertEquals("TEST-002", resultado.getCodigofabricante());
        assertEquals(new BigDecimal("3000.00"), resultado.getPreco());
        assertEquals(Integer.valueOf(15), resultado.getEstoque());
        verify(produtoRepository).findById(1L);
        verify(produtoRepository).save(any(Produto.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarProdutoInexistente() {
        // Arrange
        Produto produtoAtualizado = new Produto("Teste", "TEST", new BigDecimal("100.00"), 1);
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> produtoService.atualizar(99L, produtoAtualizado));
        verify(produtoRepository).findById(99L);
        verify(produtoRepository, never()).save(any());
    }

    @Test
    void deveDeletarProdutoExistente() {
        // Arrange
        when(produtoRepository.existsById(1L)).thenReturn(true);

        // Act
        assertDoesNotThrow(() -> produtoService.deletar(1L));

        // Assert
        verify(produtoRepository).existsById(1L);
        verify(produtoRepository).deleteById(1L);
    }

    @Test
    void deveLancarExcecaoAoDeletarProdutoInexistente() {
        // Arrange
        when(produtoRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> produtoService.deletar(99L));
        verify(produtoRepository).existsById(99L);
        verify(produtoRepository, never()).deleteById(any());
    }

    @Test
    void deveListarProdutosPaginado() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Produto> produtos = Arrays.asList(produto);
        Page<Produto> page = new PageImpl<>(produtos, pageable, 1);
        
        when(produtoRepository.findAll(pageable)).thenReturn(page);

        // Act
        Page<Produto> resultado = produtoService.listarTodosPaginado(pageable);

        // Assert
        assertEquals(1, resultado.getTotalElements());
        assertEquals(1, resultado.getContent().size());
        assertEquals("Notebook Test", resultado.getContent().get(0).getDescricao());
        verify(produtoRepository).findAll(pageable);
    }

    @Test
    void deveBuscarPorDescricaoPaginado() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Produto> produtos = Arrays.asList(produto);
        Page<Produto> page = new PageImpl<>(produtos, pageable, 1);
        
        when(produtoRepository.findByDescricaoContainingIgnoreCase("notebook", pageable))
            .thenReturn(page);

        // Act
        Page<Produto> resultado = produtoService.buscarPorDescricaoPaginado("notebook", pageable);

        // Assert
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Notebook Test", resultado.getContent().get(0).getDescricao());
        verify(produtoRepository).findByDescricaoContainingIgnoreCase("notebook", pageable);
    }
}