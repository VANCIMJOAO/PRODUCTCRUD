package com.myp7.produto.config;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import com.myp7.produto.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DevDataLoader implements CommandLineRunner {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Override
    public void run(String... args) throws Exception {
        if (produtoRepository.count() == 0) {
            System.out.println("Carregando dados de exemplo...");
            
            // Produto 1: Notebook com embalagens
            Produto notebook = new Produto("Notebook Dell XPS", "DELL-XPS-001", new BigDecimal("3500.00"), 5);
            notebook.adicionarEmbalagem(new ProdutoEmbalagem("Caixa Original", "1"));
            notebook.adicionarEmbalagem(new ProdutoEmbalagem("Embalagem de Proteção", "1"));
            produtoRepository.save(notebook);
            
            // Produto 2: Mouse com embalagem
            Produto mouse = new Produto("Mouse Logitech MX", "LGT-MX-150", new BigDecimal("150.00"), 10);
            mouse.adicionarEmbalagem(new ProdutoEmbalagem("Blister", "1"));
            produtoRepository.save(mouse);
            
            // Produto 3: Teclado com embalagens
            Produto teclado = new Produto("Teclado Mecânico RGB", "TEC-RGB-250", new BigDecimal("250.00"), 8);
            teclado.adicionarEmbalagem(new ProdutoEmbalagem("Caixa de Papelão", "1"));
            teclado.adicionarEmbalagem(new ProdutoEmbalagem("Saco Plástico", "1"));
            produtoRepository.save(teclado);
            
            // Produto 4: Monitor sem embalagens específicas
            Produto monitor = new Produto("Monitor 4K LG", "LG-4K-001", new BigDecimal("1200.00"), 3);
            produtoRepository.save(monitor);
            
            System.out.println("Dados de exemplo carregados!");
        }
    }
}