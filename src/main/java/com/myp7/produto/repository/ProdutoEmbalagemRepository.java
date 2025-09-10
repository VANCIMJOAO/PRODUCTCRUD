package com.myp7.produto.repository;

import com.myp7.produto.entity.ProdutoEmbalagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoEmbalagemRepository extends JpaRepository<ProdutoEmbalagem, Long> {
    
    List<ProdutoEmbalagem> findByProdutoId(Long produtoId);
    
    void deleteByProdutoId(Long produtoId);
}