package com.myp7.produto.dto;

import com.myp7.produto.entity.Produto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ProdutoResponseDTO {
    
    private Long id;
    private String descricao;
    private String codigofabricante;
    private BigDecimal preco;
    private Integer estoque;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private List<ProdutoEmbalagemDTO> embalagens;
    
    // Construtor que converte da entidade
    public ProdutoResponseDTO(Produto produto) {
        this.id = produto.getId();
        this.descricao = produto.getDescricao();
        this.codigofabricante = produto.getCodigofabricante();
        this.preco = produto.getPreco();
        this.estoque = produto.getEstoque();
        this.dataCriacao = produto.getDataCriacao();
        this.dataAtualizacao = produto.getDataAtualizacao();
        
        // Converter embalagens
        if (produto.getEmbalagens() != null) {
            this.embalagens = produto.getEmbalagens().stream()
                .map(emb -> {
                    ProdutoEmbalagemDTO dto = new ProdutoEmbalagemDTO();
                    dto.setIdProdutoEmbalagem(emb.getIdProdutoEmbalagem());
                    dto.setTipoembalagem(emb.getTipoembalagem());
                    dto.setQuantidade(emb.getQuantidade());
                    return dto;
                })
                .collect(Collectors.toList());
        }
    }
    
    // Construtor padrão
    public ProdutoResponseDTO() {}
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public String getCodigofabricante() { return codigofabricante; }
    public void setCodigofabricante(String codigofabricante) { this.codigofabricante = codigofabricante; }
    
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    
    public Integer getEstoque() { return estoque; }
    public void setEstoque(Integer estoque) { this.estoque = estoque; }
    
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
    
    public List<ProdutoEmbalagemDTO> getEmbalagens() { return embalagens; }
    public void setEmbalagens(List<ProdutoEmbalagemDTO> embalagens) { this.embalagens = embalagens; }
}