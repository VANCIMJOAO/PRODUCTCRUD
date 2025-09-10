package com.myp7.produto.dto;

import jakarta.validation.constraints.*;

public class ProdutoEmbalagemDTO {
    
    private Long idProdutoEmbalagem;
    
    @NotBlank(message = "Tipo de embalagem é obrigatório")
    @Size(max = 45, message = "Tipo de embalagem deve ter até 45 caracteres")
    private String tipoembalagem;
    
    @NotBlank(message = "Quantidade é obrigatória")
    @Size(max = 45, message = "Quantidade deve ter até 45 caracteres")
    private String quantidade;
    
    // Construtores
    public ProdutoEmbalagemDTO() {}
    
    public ProdutoEmbalagemDTO(String tipoembalagem, String quantidade) {
        this.tipoembalagem = tipoembalagem;
        this.quantidade = quantidade;
    }
    
    // Getters e Setters
    public Long getIdProdutoEmbalagem() { return idProdutoEmbalagem; }
    public void setIdProdutoEmbalagem(Long idProdutoEmbalagem) { this.idProdutoEmbalagem = idProdutoEmbalagem; }
    
    public String getTipoembalagem() { return tipoembalagem; }
    public void setTipoembalagem(String tipoembalagem) { this.tipoembalagem = tipoembalagem; }
    
    public String getQuantidade() { return quantidade; }
    public void setQuantidade(String quantidade) { this.quantidade = quantidade; }
}