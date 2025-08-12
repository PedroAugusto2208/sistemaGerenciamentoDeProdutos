package com.uniube.bdcursor;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.Produto;
import com.uniube.bdcursor.model.AnaliseConfianca;
import com.uniube.bdcursor.service.ProdutoService;
import com.uniube.bdcursor.service.AnaliseConfiancaService;
import com.uniube.bdcursor.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Sistema de Gerenciamento de Produtos - Demonstração Completa
 * 
 * Este sistema demonstra a integração Java + MySQL com:
 * - Operações CRUD completas
 * - Análise de confiança com mineração de dados
 * - Estratégia de negócio baseada em análise
 * - Uso de procedures, transações, commit/rollback
 * - Cursor para processamento de dados
 * - Integração com JSON (formato NoSQL)
 */
public class SistemaGerenciamentoProdutos {
    
    private static final Logger logger = LoggerFactory.getLogger(SistemaGerenciamentoProdutos.class);
    
    public static void main(String[] args) {
        logger.info("=== SISTEMA DE GERENCIAMENTO DE PRODUTOS - BD CURSOR ===");
        
        try {
            // Testar conexão com banco de dados
            if (!testarConexao()) {
                logger.error("Falha na conexão com banco de dados. Verifique as configurações.");
                return;
            }
            
            // Demonstrar todas as funcionalidades
            demonstrarFuncionalidades();
            
        } catch (Exception e) {
            logger.error("Erro durante execução do sistema: {}", e.getMessage(), e);
        } finally {
            // Fechar conexão
            DatabaseConfig.getInstance().closeConnection();
        }
    }
    
    /**
     * Testa a conexão com o banco de dados
     */
    private static boolean testarConexao() {
        logger.info("Testando conexão com banco de dados...");
        boolean conectado = DatabaseConfig.getInstance().testConnection();
        
        if (conectado) {
            logger.info("✓ Conexão com banco de dados estabelecida com sucesso");
        } else {
            logger.error("✗ Falha na conexão com banco de dados");
        }
        
        return conectado;
    }
    
    /**
     * Demonstra todas as funcionalidades do sistema
     */
    private static void demonstrarFuncionalidades() {
        logger.info("\n=== DEMONSTRAÇÃO DAS FUNCIONALIDADES ===\n");
        
        ProdutoService produtoService = new ProdutoService();
        AnaliseConfiancaService analiseService = new AnaliseConfiancaService();
        
        // 1. Demonstrar formato JSON NoSQL
        demonstrarJsonNoSQL();
        
        // 2. Operações CRUD
        demonstrarOperacoesCRUD(produtoService);
        
        // 3. Análise de confiança
        demonstrarAnaliseConfianca(analiseService);
        
        // 4. Estratégia de negócio
        demonstrarEstrategiaNegocio(analiseService);
        
        // 5. Relatórios e consultas
        demonstrarRelatorios(produtoService, analiseService);
        
        logger.info("\n=== DEMONSTRAÇÃO CONCLUÍDA COM SUCESSO ===");
    }
    
    /**
     * Demonstra o formato JSON NoSQL
     */
    private static void demonstrarJsonNoSQL() {
        logger.info("1. EXEMPLO DE REGISTRO JSON (FORMATO NOSQL)");
        logger.info("=============================================");
        
        String jsonExemplo = JsonUtil.gerarExemploJsonProduto();
        logger.info("Exemplo de produto em formato JSON NoSQL:");
        logger.info(jsonExemplo);
        logger.info("");
    }
    
    /**
     * Demonstra as operações CRUD
     */
    private static void demonstrarOperacoesCRUD(ProdutoService produtoService) {
        logger.info("2. OPERAÇÕES CRUD");
        logger.info("==================");
        
        // CREATE - Inserir produto
        logger.info("CREATE - Inserindo novo produto...");
        Produto novoProduto = new Produto(
            "Mouse Wireless Logitech",
            "Mouse sem fio com sensor óptico de alta precisão",
            new BigDecimal("89.90"),
            30,
            "Periféricos"
        );
        
        boolean inserido = produtoService.cadastrarProduto(novoProduto);
        if (inserido) {
            logger.info("✓ Produto inserido com sucesso. ID: {}", novoProduto.getId());
        } else {
            logger.error("✗ Falha ao inserir produto");
        }
        
        // READ - Buscar produto
        logger.info("READ - Buscando produto por ID...");
        Optional<Produto> produtoEncontrado = produtoService.buscarProdutoPorId(novoProduto.getId());
        if (produtoEncontrado.isPresent()) {
            logger.info("✓ Produto encontrado: {}", produtoEncontrado.get().getNome());
        } else {
            logger.error("✗ Produto não encontrado");
        }
        
        // UPDATE - Atualizar produto
        logger.info("UPDATE - Atualizando produto...");
        if (produtoEncontrado.isPresent()) {
            Produto produto = produtoEncontrado.get();
            produto.setPreco(new BigDecimal("79.90"));
            produto.setQuantidadeEstoque(25);
            
            boolean atualizado = produtoService.atualizarProduto(produto);
            if (atualizado) {
                logger.info("✓ Produto atualizado com sucesso");
            } else {
                logger.error("✗ Falha ao atualizar produto");
            }
        }
        
        // DELETE - Remover produto (soft delete)
        logger.info("DELETE - Removendo produto (soft delete)...");
        boolean removido = produtoService.removerProduto(novoProduto.getId());
        if (removido) {
            logger.info("✓ Produto removido com sucesso");
        } else {
            logger.error("✗ Falha ao remover produto");
        }
        
        logger.info("");
    }
    
    /**
     * Demonstra a análise de confiança
     */
    private static void demonstrarAnaliseConfianca(AnaliseConfiancaService analiseService) {
        logger.info("3. ANÁLISE DE CONFIANÇA (MINERAÇÃO DE DADOS)");
        logger.info("=============================================");
        
        // Executar análise de confiança
        logger.info("Executando análise de confiança...");
        boolean sucesso = analiseService.executarAnaliseConfianca();
        
        if (sucesso) {
            logger.info("✓ Análise de confiança executada com sucesso");
            
            // Listar análises
            List<AnaliseConfianca> todasAnalises = analiseService.listarTodasAnalises();
            logger.info("Total de produtos analisados: {}", todasAnalises.size());
            
            // Mostrar produtos com alta confiança
            List<AnaliseConfianca> altaConfianca = analiseService.listarAltaConfianca();
            logger.info("Produtos com alta confiança (≥0.80): {}", altaConfianca.size());
            
            // Mostrar produtos com baixa confiança
            List<AnaliseConfianca> baixaConfianca = analiseService.listarBaixaConfianca();
            logger.info("Produtos com baixa confiança (<0.70): {}", baixaConfianca.size());
            
            // Estatísticas
            AnaliseConfiancaService.EstatisticasConfianca estatisticas = analiseService.calcularEstatisticas();
            logger.info("Estatísticas de confiança:");
            logger.info("  - Score médio: {}", estatisticas.getMediaScore());
            logger.info("  - Score máximo: {}", estatisticas.getMaxScore());
            logger.info("  - Score mínimo: {}", estatisticas.getMinScore());
            logger.info("  - Total de vendas: {}", estatisticas.getTotalVendas());
            
        } else {
            logger.error("✗ Falha ao executar análise de confiança");
        }
        
        logger.info("");
    }
    
    /**
     * Demonstra a estratégia de negócio
     */
    private static void demonstrarEstrategiaNegocio(AnaliseConfiancaService analiseService) {
        logger.info("4. ESTRATÉGIA DE NEGÓCIO");
        logger.info("=========================");
        
        logger.info("Gerando estratégias de negócio baseadas na análise de confiança...");
        List<String> estrategias = analiseService.gerarEstrategiasNegocio();
        
        if (!estrategias.isEmpty()) {
            logger.info("✓ Estratégias geradas com sucesso:");
            for (String estrategia : estrategias) {
                logger.info("  - {}", estrategia);
            }
        } else {
            logger.warn("Nenhuma estratégia foi gerada");
        }
        
        logger.info("");
    }
    
    /**
     * Demonstra relatórios e consultas
     */
    private static void demonstrarRelatorios(ProdutoService produtoService, AnaliseConfiancaService analiseService) {
        logger.info("5. RELATÓRIOS E CONSULTAS");
        logger.info("==========================");
        
        // Listar todos os produtos
        List<Produto> todosProdutos = produtoService.listarTodosProdutos();
        logger.info("Total de produtos ativos: {}", todosProdutos.size());
        
        // Produtos por categoria
        List<Produto> produtosEletronicos = produtoService.listarProdutosPorCategoria("Eletrônicos");
        logger.info("Produtos da categoria 'Eletrônicos': {}", produtosEletronicos.size());
        
        // Produtos com estoque baixo
        List<Produto> estoqueBaixo = produtoService.listarProdutosComEstoqueBaixo(10);
        logger.info("Produtos com estoque baixo (≤10): {}", estoqueBaixo.size());
        
        // Valor total em estoque por categoria
        BigDecimal valorEletronicos = produtoService.calcularValorEstoquePorCategoria("Eletrônicos");
        logger.info("Valor total em estoque - Eletrônicos: R$ {}", valorEletronicos);
        
        BigDecimal valorPerifericos = produtoService.calcularValorEstoquePorCategoria("Periféricos");
        logger.info("Valor total em estoque - Periféricos: R$ {}", valorPerifericos);
        
        // Relatório completo de confiança
        AnaliseConfiancaService.RelatorioConfianca relatorio = analiseService.gerarRelatorio();
        logger.info("Relatório de confiança gerado com {} estratégias", relatorio.getEstrategias().size());
        
        logger.info("");
    }
} 