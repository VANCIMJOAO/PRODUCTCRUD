package com.myp7.produto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProdutoRequestDTO {
    
    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 3, max = 45, message = "Descrição deve ter entre 3 e 45 caracteres")
    private String descricao;
    
    @Size(max = 45, message = "Código fabricante deve ter até 45 caracteres")
    private String codigofabricante;
    
    @NotNull(message = "Preço é obrigatório")
    @Positive(message = "Preço deve ser positivo")
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    private BigDecimal preco;
    
    @NotNull(message = "Estoque é obrigatório")
    @Min(value = 0, message = "Estoque não pode ser negativo")
    private Integer estoque;
    
    @Valid
    private List<ProdutoEmbalagemDTO> embalagens = new ArrayList<>();
    
    // Construtores
    public ProdutoRequestDTO() {}
    
    public ProdutoRequestDTO(String descricao, String codigofabricante, BigDecimal preco, Integer estoque) {
        this.descricao = descricao;
        this.codigofabricante = codigofabricante;
        this.preco = preco;
        this.estoque = estoque;
    }
    
    // Getters e Setters
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public String getCodigofabricante() { return codigofabricante; }
    public void setCodigofabricante(String codigofabricante) { this.codigofabricante = codigofabricante; }
    
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    
    public Integer getEstoque() { return estoque; }
    public void setEstoque(Integer estoque) { this.estoque = estoque; }
    
    public List<ProdutoEmbalagemDTO> getEmbalagens() { return embalagens; }
    public void setEmbalagens(List<ProdutoEmbalagemDTO> embalagens) { this.embalagens = embalagens; }
}