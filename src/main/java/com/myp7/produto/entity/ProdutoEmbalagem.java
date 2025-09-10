package com.myp7.produto.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "produto_embalagem")
public class ProdutoEmbalagem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProdutoEmbalagem;
    
    @NotBlank(message = "Tipo de embalagem é obrigatório")
    @Size(max = 45, message = "Tipo de embalagem deve ter até 45 caracteres")
    @Column(name = "tipoembalagem", length = 45)
    private String tipoembalagem;
    
    @NotBlank(message = "Quantidade é obrigatória")
    @Size(max = 45, message = "Quantidade deve ter até 45 caracteres")
    @Column(name = "quantidade", length = 45)
    private String quantidade;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idProduto", nullable = false)
    private Produto produto;
    
    // Construtores
    public ProdutoEmbalagem() {}
    
    public ProdutoEmbalagem(String tipoembalagem, String quantidade) {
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
    
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    
    @Override
    public String toString() {
        return "ProdutoEmbalagem{" +
                "idProdutoEmbalagem=" + idProdutoEmbalagem +
                ", tipoembalagem='" + tipoembalagem + '\'' +
                ", quantidade='" + quantidade + '\'' +
                '}';
    }
}