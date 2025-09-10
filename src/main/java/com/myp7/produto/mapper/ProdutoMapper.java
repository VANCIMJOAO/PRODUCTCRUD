package com.myp7.produto.mapper;

import com.myp7.produto.dto.ProdutoRequestDTO;
import com.myp7.produto.dto.ProdutoResponseDTO;
import com.myp7.produto.entity.Produto;
import com.myp7.produto.entity.ProdutoEmbalagem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProdutoMapper {
    
    public Produto toEntity(ProdutoRequestDTO dto) {
        Produto produto = new Produto(dto.getDescricao(), dto.getCodigofabricante(), 
                                    dto.getPreco(), dto.getEstoque());
        
        // Mapear embalagens
        if (dto.getEmbalagens() != null && !dto.getEmbalagens().isEmpty()) {
            dto.getEmbalagens().forEach(embDto -> {
                ProdutoEmbalagem embalagem = new ProdutoEmbalagem(
                    embDto.getTipoembalagem(), 
                    embDto.getQuantidade()
                );
                produto.adicionarEmbalagem(embalagem);
            });
        }
        
        return produto;
    }
    
    public ProdutoResponseDTO toResponseDTO(Produto produto) {
        return new ProdutoResponseDTO(produto);
    }
    
    public List<ProdutoResponseDTO> toResponseDTOList(List<Produto> produtos) {
        return produtos.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public void updateEntityFromDTO(Produto produto, ProdutoRequestDTO dto) {
        produto.setDescricao(dto.getDescricao());
        produto.setCodigofabricante(dto.getCodigofabricante());
        produto.setPreco(dto.getPreco());
        produto.setEstoque(dto.getEstoque());
        
        // Atualizar embalagens - limpar e recriar
        produto.getEmbalagens().clear();
        if (dto.getEmbalagens() != null) {
            dto.getEmbalagens().forEach(embDto -> {
                ProdutoEmbalagem embalagem = new ProdutoEmbalagem(
                    embDto.getTipoembalagem(), 
                    embDto.getQuantidade()
                );
                produto.adicionarEmbalagem(embalagem);
            });
        }
    }
}