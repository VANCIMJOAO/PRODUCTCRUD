package com.myp7.produto.mapper;

import com.myp7.produto.dto.ProdutoEmbalagemDTO;
import com.myp7.produto.dto.ProdutoRequestDTO;
import com.myp7.produto.dto.ProdutoResponseDTO;
import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoMapperTest {

    private ProdutoMapper produtoMapper;
    private ProdutoRequestDTO produtoRequestDTO;
    private Produto produto;

    @BeforeEach
    void setUp() {
        produtoMapper = new ProdutoMapper();
        
        // Setup DTO
        produtoRequestDTO = new ProdutoRequestDTO();
        produtoRequestDTO.setDescricao("Produto Teste");
        produtoRequestDTO.setCodigofabricante("TEST-001");
        produtoRequestDTO.setPreco(new BigDecimal("150.00"));
        produtoRequestDTO.setEstoque(10);
        
        ProdutoEmbalagemDTO embalagemDTO1 = new ProdutoEmbalagemDTO("Caixa", "1");
        ProdutoEmbalagemDTO embalagemDTO2 = new ProdutoEmbalagemDTO("Plástico", "2");
        produtoRequestDTO.setEmbalagens(Arrays.asList(embalagemDTO1, embalagemDTO2));
        
        // Setup Entity
        produto = new Produto("Produto Entity", "ENT-001", new BigDecimal("200.00"), 5);
        produto.setId(1L);
        
        ProdutoEmbalagem embalagem1 = new ProdutoEmbalagem("Caixa Original", "1");
        ProdutoEmbalagem embalagem2 = new ProdutoEmbalagem("Envelope", "1");
        produto.adicionarEmbalagem(embalagem1);
        produto.adicionarEmbalagem(embalagem2);
    }

    @Test
    void deveConverterRequestDTOParaEntity() {
        // Act
        Produto resultado = produtoMapper.toEntity(produtoRequestDTO);

        // Assert
        assertEquals("Produto Teste", resultado.getDescricao());
        assertEquals("TEST-001", resultado.getCodigofabricante());
        assertEquals(new BigDecimal("150.00"), resultado.getPreco());
        assertEquals(Integer.valueOf(10), resultado.getEstoque());
        assertEquals(2, resultado.getEmbalagens().size());
        assertEquals("Caixa", resultado.getEmbalagens().get(0).getTipoembalagem());
        assertEquals("1", resultado.getEmbalagens().get(0).getQuantidade());
    }

    @Test
    void deveConverterEntityParaResponseDTO() {
        // Act
        ProdutoResponseDTO resultado = produtoMapper.toResponseDTO(produto);

        // Assert
        assertEquals(Long.valueOf(1), resultado.getId());
        assertEquals("Produto Entity", resultado.getDescricao());
        assertEquals("ENT-001", resultado.getCodigofabricante());
        assertEquals(new BigDecimal("200.00"), resultado.getPreco());
        assertEquals(Integer.valueOf(5), resultado.getEstoque());
        assertEquals(2, resultado.getEmbalagens().size());
        assertEquals("Caixa Original", resultado.getEmbalagens().get(0).getTipoembalagem());
    }

    @Test
    void deveConverterListaDeEntitiesParaResponseDTOList() {
        // Arrange
        List<Produto> produtos = Arrays.asList(produto);

        // Act
        List<ProdutoResponseDTO> resultado = produtoMapper.toResponseDTOList(produtos);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Produto Entity", resultado.get(0).getDescricao());
        assertEquals(2, resultado.get(0).getEmbalagens().size());
    }

    @Test
    void deveAtualizarEntityAPartirDeDTO() {
        // Act
        produtoMapper.updateEntityFromDTO(produto, produtoRequestDTO);

        // Assert
        assertEquals("Produto Teste", produto.getDescricao());
        assertEquals("TEST-001", produto.getCodigofabricante());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(Integer.valueOf(10), produto.getEstoque());
        assertEquals(2, produto.getEmbalagens().size());
        assertEquals("Caixa", produto.getEmbalagens().get(0).getTipoembalagem());
    }

    @Test
    void deveTrabalharComEmbalagemVazia() {
        // Arrange
        ProdutoRequestDTO dtoSemEmbalagem = new ProdutoRequestDTO();
        dtoSemEmbalagem.setDescricao("Produto Simples");
        dtoSemEmbalagem.setPreco(new BigDecimal("100.00"));
        dtoSemEmbalagem.setEstoque(5);

        // Act
        Produto resultado = produtoMapper.toEntity(dtoSemEmbalagem);

        // Assert
        assertEquals("Produto Simples", resultado.getDescricao());
        assertTrue(resultado.getEmbalagens().isEmpty());
    }
}