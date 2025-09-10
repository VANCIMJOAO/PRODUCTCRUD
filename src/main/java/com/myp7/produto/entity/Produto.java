package com.myp7.produto.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 3, max = 45, message = "Descrição deve ter entre 3 e 45 caracteres")
    @Column(name = "descricao", nullable = false, length = 45)
    private String descricao;

    @Size(max = 45, message = "Código fabricante deve ter até 45 caracteres")
    @Column(name = "codigofabricante", length = 45)
    private String codigofabricante;

    // Mantendo campos extras para completar o CRUD
    @NotNull(message = "Preço é obrigatório")
    @Positive(message = "Preço deve ser positivo")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "Estoque é obrigatório")
    @Min(value = 0, message = "Estoque não pode ser negativo")
    @Column(nullable = false)
    private Integer estoque;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // Relacionamento One-to-Many com ProdutoEmbalagem
    @OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<ProdutoEmbalagem> embalagens = new ArrayList<>();

    // Construtores
    public Produto() {}

    public Produto(String descricao, BigDecimal preco, Integer estoque) {
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
    }

    public Produto(String descricao, String codigofabricante, BigDecimal preco, Integer estoque) {
        this.descricao = descricao;
        this.codigofabricante = codigofabricante;
        this.preco = preco;
        this.estoque = estoque;
    }

    // Métodos de callback JPA
    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
        dataAtualizacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
    }

    // Métodos auxiliares para gerenciar embalagens
    public void adicionarEmbalagem(ProdutoEmbalagem embalagem) {
        embalagens.add(embalagem);
        embalagem.setProduto(this);
    }

    public void removerEmbalagem(ProdutoEmbalagem embalagem) {
        embalagens.remove(embalagem);
        embalagem.setProduto(null);
    }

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

    public List<ProdutoEmbalagem> getEmbalagens() { return embalagens; }
    public void setEmbalagens(List<ProdutoEmbalagem> embalagens) { 
        this.embalagens.clear();
        if (embalagens != null) {
            embalagens.forEach(this::adicionarEmbalagem);
        }
    }

    @Override
    public String toString() {
        return "Produto{" +
                "id=" + id +
                ", descricao='" + descricao + '\'' +
                ", codigofabricante='" + codigofabricante + '\'' +
                ", preco=" + preco +
                ", estoque=" + estoque +
                ", embalagens=" + embalagens.size() + " item(s)" +
                '}';
    }
}