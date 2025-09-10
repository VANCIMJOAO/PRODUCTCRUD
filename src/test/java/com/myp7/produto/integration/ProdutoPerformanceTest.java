package com.myp7.produto.integration;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import com.myp7.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProdutoPerformanceTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    @BeforeEach
    void setUp() {
        produtoRepository.deleteAll(); // Limpar dados antes de cada teste
    }

    @Test
    @Transactional
    void deveInserirMuitosProdutosRapidamente() {
        // Arrange
        StopWatch stopWatch = new StopWatch();
        int quantidadeProdutos = 1000;

        // Act
        stopWatch.start();
        List<Produto> produtos = new ArrayList<>();
        
        for (int i = 0; i < quantidadeProdutos; i++) {
            Produto produto = new Produto("Produto " + i, "COD-" + i, 
                                        new BigDecimal("100.00"), 10);
            produto.adicionarEmbalagem(new ProdutoEmbalagem("Caixa " + i, "1"));
            produtos.add(produto);
        }
        
        produtoRepository.saveAll(produtos);
        produtoRepository.flush(); // Garantir que foi persistido
        stopWatch.stop();

        // Assert
        long totalProdutos = produtoRepository.count();
        assertEquals(quantidadeProdutos, totalProdutos, "Quantidade de produtos inseridos deve ser exata");
        
        System.out.println("Tempo para inserir " + quantidadeProdutos + 
                          " produtos: " + stopWatch.getTotalTimeMillis() + "ms");
        
        // Deve ser menos que 5 segundos para 1000 produtos
        assertTrue(stopWatch.getTotalTimeMillis() < 5000);
    }

    @Test
    void deveBuscarConcorrentementeSemErros() throws Exception {
        // Arrange
        criarProdutosDeTeste(100);
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Future<List<Produto>>> futures = new ArrayList<>();

        // Act
        for (int i = 0; i < 20; i++) {
            Future<List<Produto>> future = executor.submit(() -> 
                produtoRepository.findByDescricaoContainingIgnoreCase("Produto")
            );
            futures.add(future);
        }

        // Assert
        for (Future<List<Produto>> future : futures) {
            List<Produto> resultado = future.get();
            assertEquals(100, resultado.size());
        }
        
        executor.shutdown();
    }

    private void criarProdutosDeTeste(int quantidade) {
        List<Produto> produtos = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            Produto produto = new Produto("Produto " + i, "TEST-" + i, 
                                        new BigDecimal("50.00"), 5);
            produtos.add(produto);
        }
        produtoRepository.saveAll(produtos);
        produtoRepository.flush();
    }
}