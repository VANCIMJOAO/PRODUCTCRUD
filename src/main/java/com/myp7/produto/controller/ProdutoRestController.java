package com.myp7.produto.controller;

import com.myp7.produto.dto.ProdutoRequestDTO;
import com.myp7.produto.dto.ProdutoResponseDTO;
import com.myp7.produto.entity.Produto;
import com.myp7.produto.mapper.ProdutoMapper;
import com.myp7.produto.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


import java.net.URI;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
@Tag(name = "Produtos", description = "API para gerenciamento de produtos")
public class ProdutoRestController {

    @Autowired
    private ProdutoService produtoService;
    
    @Autowired
    private ProdutoMapper produtoMapper;

    @Operation(summary = "Listar produtos", description = "Retorna lista paginada de produtos com filtro opcional")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    })
    @GetMapping
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
            @Parameter(description = "Filtro por descrição") @RequestParam(required = false) String descricao,
            @Parameter(description = "Página (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Ordenação") @RequestParam(defaultValue = "id") String sort,
            @Parameter(description = "Direção da ordenação") @RequestParam(defaultValue = "ASC") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<Produto> produtos;
        if (descricao != null && !descricao.trim().isEmpty()) {
            produtos = produtoService.buscarPorDescricaoPaginado(descricao, pageable);
        } else {
            produtos = produtoService.listarTodosPaginado(pageable);
        }
        
        Page<ProdutoResponseDTO> response = produtos.map(produtoMapper::toResponseDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Buscar produto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {
        return produtoService.buscarPorId(id)
                .map(produto -> ResponseEntity.ok(produtoMapper.toResponseDTO(produto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Criar novo produto")
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(@Valid @RequestBody ProdutoRequestDTO produtoDTO) {
        Produto produto = produtoMapper.toEntity(produtoDTO);
        Produto produtoSalvo = produtoService.criar(produto);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(produtoSalvo.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(produtoMapper.toResponseDTO(produtoSalvo));
    }

    @Operation(summary = "Atualizar produto")
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable Long id, 
            @Valid @RequestBody ProdutoRequestDTO produtoDTO) {
        
        Produto produtoAtualizado = produtoService.atualizar(id, produtoMapper.toEntity(produtoDTO));
        return ResponseEntity.ok(produtoMapper.toResponseDTO(produtoAtualizado));
    }

    @Operation(summary = "Deletar produto")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}