package com.myp7.produto.service;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.repository.ProdutoRepository;
import org.springframework.data.domain.Page;        
import org.springframework.data.domain.Pageable;   
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

  

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Produto> buscarPorId(Long id) {
        return produtoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) return listarTodos();
        return produtoRepository.findByDescricaoContainingIgnoreCase(descricao.trim());
    }

    public Produto criar(Produto produto) {
        if (produtoRepository.existsByDescricaoIgnoreCase(produto.getDescricao())) {
            throw new IllegalArgumentException("Já existe um produto com esta descrição");
        }
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long id, Produto in) {
        return produtoRepository.findById(id)
            .map(p -> {
                p.setDescricao(in.getDescricao());
                p.setCodigofabricante(in.getCodigofabricante());
                p.setPreco(in.getPreco());
                p.setEstoque(in.getEstoque());
                p.setEmbalagens(in.getEmbalagens());
                return produtoRepository.save(p);
            })
            .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public void deletar(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new RuntimeException("Produto não encontrado");
        }
        produtoRepository.deleteById(id);
    }



    @Transactional(readOnly = true)
    public Page<Produto> listarTodosPaginado(Pageable pageable) {
        return produtoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Produto> buscarPorDescricaoPaginado(String descricao, Pageable pageable) {
        String termo = (descricao == null) ? "" : descricao.trim();
        return produtoRepository.findByDescricaoContainingIgnoreCase(termo, pageable);
    }
}
