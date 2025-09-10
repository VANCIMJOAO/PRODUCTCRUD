package com.myp7.produto.repository;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ProdutoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProdutoRepository produtoRepository;

    private Produto produto1;
    private Produto produto2;

    @BeforeEach
    void setUp() {
        produto1 = new Produto("Notebook Dell", "DELL-001", new BigDecimal("2500.00"), 5);
        produto1.adicionarEmbalagem(new ProdutoEmbalagem("Caixa Original", "1"));
        
        produto2 = new Produto("Mouse Logitech", "LOG-002", new BigDecimal("150.00"), 10);
        produto2.adicionarEmbalagem(new ProdutoEmbalagem("Blister", "1"));
        
        entityManager.persistAndFlush(produto1);
        entityManager.persistAndFlush(produto2);
    }

    @Test
    void deveBuscarPorDescricaoContendoTexto() {
        // Act
        List<Produto> resultado = produtoRepository.findByDescricaoContainingIgnoreCase("notebook");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Notebook Dell", resultado.get(0).getDescricao());
    }

    @Test
    void deveBuscarPorDescricaoIgnorandoCase() {
        // Act
        List<Produto> resultado = produtoRepository.findByDescricaoContainingIgnoreCase("DELL");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Notebook Dell", resultado.get(0).getDescricao());
    }

    @Test
    void deveRetornarVazioQuandoDescricaoNaoEncontrada() {
        // Act
        List<Produto> resultado = produtoRepository.findByDescricaoContainingIgnoreCase("inexistente");

        // Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarPorDescricaoPaginado() {
        // Act
        Page<Produto> resultado = produtoRepository.findByDescricaoContainingIgnoreCase("o", 
                                                                                        PageRequest.of(0, 1));

        // Assert
        assertEquals(2, resultado.getTotalElements());
        assertEquals(1, resultado.getContent().size());
    }

    @Test
    void deveVerificarSeExisteDescricao() {
        // Act & Assert
        assertTrue(produtoRepository.existsByDescricaoIgnoreCase("Notebook Dell"));
        assertTrue(produtoRepository.existsByDescricaoIgnoreCase("NOTEBOOK DELL"));
        assertFalse(produtoRepository.existsByDescricaoIgnoreCase("Produto Inexistente"));
    }

    @Test
    void deveCarregarEmbalagemComProduto() {
        // Act
        List<Produto> produtos = produtoRepository.findByDescricaoContainingIgnoreCase("Dell");
        Produto produto = produtos.get(0);

        // Assert
        assertEquals(1, produto.getEmbalagens().size());
        assertEquals("Caixa Original", produto.getEmbalagens().get(0).getTipoembalagem());
        assertEquals("1", produto.getEmbalagens().get(0).getQuantidade());
    }

    @Test
    void deveDeletarEmEscata() {
        // Arrange
        Long produtoId = produto1.getId();
        
        // Act
        produtoRepository.deleteById(produtoId);
        entityManager.flush();

        // Assert
        assertFalse(produtoRepository.findById(produtoId).isPresent());
    }
}