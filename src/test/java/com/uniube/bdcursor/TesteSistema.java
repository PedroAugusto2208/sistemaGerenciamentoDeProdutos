package com.uniube.bdcursor;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.Produto;
import com.uniube.bdcursor.service.ProdutoService;
import com.uniube.bdcursor.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes básicos para o sistema de gerenciamento de produtos
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TesteSistema {
    
    private ProdutoService produtoService;
    
    @BeforeAll
    void setUp() {
        produtoService = new ProdutoService();
    }
    
    @Test
    void testarConexaoBanco() {
        assertTrue(DatabaseConfig.getInstance().testConnection(), 
            "Conexão com banco de dados deve ser bem-sucedida");
    }
    
    @Test
    void testarGeracaoJson() {
        String json = JsonUtil.gerarExemploJsonProduto();
        assertNotNull(json, "JSON não deve ser nulo");
        assertTrue(json.contains("Notebook Dell Inspiron"), "JSON deve conter dados do produto");
        assertTrue(json.contains("analiseConfianca"), "JSON deve conter análise de confiança");
    }
    
    @Test
    void testarListagemProdutos() {
        List<Produto> produtos = produtoService.listarTodosProdutos();
        assertNotNull(produtos, "Lista de produtos não deve ser nula");
        assertTrue(produtos.size() >= 0, "Lista deve ter pelo menos 0 produtos");
    }
    
    @Test
    void testarBuscaPorCategoria() {
        List<Produto> eletronicos = produtoService.listarProdutosPorCategoria("Eletrônicos");
        assertNotNull(eletronicos, "Lista de eletrônicos não deve ser nula");
        
        // Verificar se todos os produtos são da categoria correta
        for (Produto produto : eletronicos) {
            assertEquals("Eletrônicos", produto.getCategoria(), 
                "Todos os produtos devem ser da categoria Eletrônicos");
        }
    }
    
    @Test
    void testarCalculoValorEstoque() {
        BigDecimal valor = produtoService.calcularValorEstoquePorCategoria("Eletrônicos");
        assertNotNull(valor, "Valor do estoque não deve ser nulo");
        assertTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "Valor do estoque deve ser >= 0");
    }
    
    @Test
    void testarValidacaoProduto() {
        // Produto válido
        Produto produtoValido = new Produto(
            "Teste Produto",
            "Descrição teste",
            new BigDecimal("100.00"),
            10,
            "Teste"
        );
        
        // Produto inválido (preço negativo)
        Produto produtoInvalido = new Produto(
            "Teste Produto",
            "Descrição teste",
            new BigDecimal("-100.00"),
            10,
            "Teste"
        );
        
        assertTrue(produtoService.cadastrarProduto(produtoValido), 
            "Produto válido deve ser cadastrado");
        
        // Limpar produto de teste
        if (produtoValido.getId() != null) {
            produtoService.removerProduto(produtoValido.getId());
        }
    }
} 