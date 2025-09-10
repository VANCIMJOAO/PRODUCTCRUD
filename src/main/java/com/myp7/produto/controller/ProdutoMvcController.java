package com.myp7.produto.controller;

import com.myp7.produto.entity.Produto;
import com.myp7.produto.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/produtos")
public class ProdutoMvcController {

    @Autowired
    private ProdutoService produtoService;

    // GET /produtos - Página de listagem com busca
    @GetMapping
    public String listar(@RequestParam(name = "descricao", required = false) String descricao, 
                        Model model) {
        
        List<Produto> produtos;
        if (descricao != null && !descricao.trim().isEmpty()) {
            produtos = produtoService.buscarPorDescricao(descricao);
            model.addAttribute("descricaoFiltro", descricao);
        } else {
            produtos = produtoService.listarTodos();
        }
        
        model.addAttribute("produtos", produtos);
        return "produtos/list";
    }

    // GET /produtos/novo - Formulário de criação
    @GetMapping("/novo")
    public String mostrarFormularioCriacao(Model model) {
        model.addAttribute("produto", new Produto());
        return "produtos/form";
    }

    // POST /produtos - Processar criação
    @PostMapping
    public String criar(@Valid @ModelAttribute Produto produto, 
                       BindingResult result, 
                       RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "produtos/form";
        }
        
        try {
            produtoService.criar(produto);
            redirectAttributes.addFlashAttribute("sucesso", "Produto criado com sucesso!");
            return "redirect:/produtos";
        } catch (IllegalArgumentException e) {
            result.rejectValue("descricao", "error.produto", e.getMessage());
            return "produtos/form";
        }
    }

    // GET /produtos/{id}/editar - Formulário de edição (BÔNUS)
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicao(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Produto> produto = produtoService.buscarPorId(id);
        
        if (produto.isPresent()) {
            model.addAttribute("produto", produto.get());
            return "produtos/form";
        } else {
            redirectAttributes.addFlashAttribute("erro", "Produto não encontrado!");
            return "redirect:/produtos";
        }
    }

    // POST /produtos/{id} - Processar edição (BÔNUS)
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, 
                           @Valid @ModelAttribute Produto produto, 
                           BindingResult result, 
                           RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            produto.setId(id); // Manter o ID para o formulário
            return "produtos/form";
        }
        
        try {
            produtoService.atualizar(id, produto);
            redirectAttributes.addFlashAttribute("sucesso", "Produto atualizado com sucesso!");
            return "redirect:/produtos";
        } catch (RuntimeException e) {
            if (e.getMessage().contains("não encontrado")) {
                redirectAttributes.addFlashAttribute("erro", "Produto não encontrado!");
                return "redirect:/produtos";
            } else {
                result.rejectValue("descricao", "error.produto", e.getMessage());
                produto.setId(id);
                return "produtos/form";
            }
        }
    }

    // GET /produtos/{id}/deletar - Deletar produto (BÔNUS)
    @GetMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            produtoService.deletar(id);
            redirectAttributes.addFlashAttribute("sucesso", "Produto deletado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", "Produto não encontrado!");
        }
        return "redirect:/produtos";
    }
}