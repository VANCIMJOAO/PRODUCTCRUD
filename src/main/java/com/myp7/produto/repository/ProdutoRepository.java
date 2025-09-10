package com.myp7.produto.repository;

import com.myp7.produto.entity.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Query method para buscar por descrição (contém texto)
    List<Produto> findByDescricaoContainingIgnoreCase(String descricao);
    
    // Versão paginada
    Page<Produto> findByDescricaoContainingIgnoreCase(String descricao, Pageable pageable);

    // Alternativa usando JPQL personalizada
    @Query("SELECT p FROM Produto p WHERE LOWER(p.descricao) LIKE LOWER(CONCAT('%', :descricao, '%'))")
    List<Produto> buscarPorDescricao(@Param("descricao") String descricao);

    // Verificar se já existe produto com descrição exata
    boolean existsByDescricaoIgnoreCase(String descricao);
    
    // Busca mais avançada com JPQL
    @Query("SELECT p FROM Produto p WHERE " +
           "(:descricao IS NULL OR LOWER(p.descricao) LIKE LOWER(CONCAT('%', :descricao, '%'))) AND " +
           "(:precoMin IS NULL OR p.preco >= :precoMin) AND " +
           "(:precoMax IS NULL OR p.preco <= :precoMax)")
    Page<Produto> buscarComFiltros(@Param("descricao") String descricao,
                                   @Param("precoMin") java.math.BigDecimal precoMin,
                                   @Param("precoMax") java.math.BigDecimal precoMax,
                                   Pageable pageable);
}