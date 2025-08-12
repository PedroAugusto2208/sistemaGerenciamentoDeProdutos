package com.uniube.bdcursor.service;

import com.uniube.bdcursor.dao.ProdutoDAO;
import com.uniube.bdcursor.model.Produto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Serviço para operações de negócio com Produtos
 */
public class ProdutoService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProdutoService.class);
    private final ProdutoDAO produtoDAO;
    
    public ProdutoService() {
        this.produtoDAO = new ProdutoDAO();
    }
    
    /**
     * Cadastra um novo produto com validações
     */
    public boolean cadastrarProduto(Produto produto) {
        // Validações de negócio
        if (!validarProduto(produto)) {
            return false;
        }
        
        return produtoDAO.inserir(produto);
    }
    
    /**
     * Busca produto por ID
     */
    public Optional<Produto> buscarProdutoPorId(int id) {
        return produtoDAO.buscarPorId(id);
    }
    
    /**
     * Lista todos os produtos ativos
     */
    public List<Produto> listarTodosProdutos() {
        produtoDAO.removerTodosInativos();
        return produtoDAO.buscarTodos();
    }
    
    /**
     * Lista produtos por categoria
     */
    public List<Produto> listarProdutosPorCategoria(String categoria) {
        return produtoDAO.buscarPorCategoria(categoria);
    }
    
    /**
     * Atualiza um produto
     */
    public boolean atualizarProduto(Produto produto) {
        if (!validarProduto(produto)) {
            return false;
        }
        
        return produtoDAO.atualizar(produto);
    }
    
    /**
     * Remove um produto (soft delete)
     */
    public boolean removerProduto(int id) {
        return produtoDAO.remover(id);
    }
    
    /**
     * Atualiza o estoque de um produto
     */
    public boolean atualizarEstoque(int produtoId, int quantidade) {
        // Validação: não permitir estoque negativo
        Optional<Produto> produtoOpt = produtoDAO.buscarPorId(produtoId);
        if (produtoOpt.isPresent()) {
            Produto produto = produtoOpt.get();
            if (produto.getQuantidadeEstoque() + quantidade < 0) {
                logger.warn("Tentativa de atualizar estoque para valor negativo. Produto ID: {}, Estoque atual: {}, Quantidade: {}", 
                    produtoId, produto.getQuantidadeEstoque(), quantidade);
                return false;
            }
        }
        
        return produtoDAO.atualizarEstoque(produtoId, quantidade);
    }
    
    /**
     * Lista produtos com estoque baixo
     */
    public List<Produto> listarProdutosComEstoqueBaixo(int limiteMinimo) {
        return produtoDAO.buscarComEstoqueBaixo(limiteMinimo);
    }
    
    /**
     * Calcula o valor total em estoque por categoria
     */
    public BigDecimal calcularValorEstoquePorCategoria(String categoria) {
        List<Produto> produtos = produtoDAO.buscarPorCategoria(categoria);
        return produtos.stream()
                .map(p -> p.getPreco().multiply(new BigDecimal(p.getQuantidadeEstoque())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Valida um produto antes de salvar
     */
    private boolean validarProduto(Produto produto) {
        if (produto == null) {
            logger.error("Produto não pode ser nulo");
            return false;
        }
        
        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            logger.error("Nome do produto é obrigatório");
            return false;
        }
        
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Preço deve ser maior que zero");
            return false;
        }
        
        if (produto.getQuantidadeEstoque() == null || produto.getQuantidadeEstoque() < 0) {
            logger.error("Quantidade em estoque não pode ser negativa");
            return false;
        }
        
        if (produto.getCategoria() == null || produto.getCategoria().trim().isEmpty()) {
            logger.error("Categoria é obrigatória");
            return false;
        }
        
        return true;
    }
    
    /**
     * Busca produtos por faixa de preço
     */
    public List<Produto> buscarPorFaixaPreco(BigDecimal precoMinimo, BigDecimal precoMaximo) {
        return produtoDAO.buscarTodos().stream()
                .filter(p -> p.getPreco().compareTo(precoMinimo) >= 0 && p.getPreco().compareTo(precoMaximo) <= 0)
                .toList();
    }
    
    /**
     * Busca produtos por nome (busca parcial)
     */
    public List<Produto> buscarPorNome(String nome) {
        String nomeBusca = nome.toLowerCase();
        return produtoDAO.buscarTodos().stream()
                .filter(p -> p.getNome().toLowerCase().contains(nomeBusca))
                .toList();
    }
} 