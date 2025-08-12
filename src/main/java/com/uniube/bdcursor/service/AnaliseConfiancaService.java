package com.uniube.bdcursor.service;

import com.uniube.bdcursor.dao.AnaliseConfiancaDAO;
import com.uniube.bdcursor.model.AnaliseConfianca;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Serviço para operações de análise de confiança e estratégia de negócio
 */
public class AnaliseConfiancaService {
    
    private static final Logger logger = LoggerFactory.getLogger(AnaliseConfiancaService.class);
    private final AnaliseConfiancaDAO analiseDAO;
    
    public AnaliseConfiancaService() {
        this.analiseDAO = new AnaliseConfiancaDAO();
    }
    
    /**
     * Executa análise de confiança para todos os produtos
     */
    public boolean executarAnaliseConfianca() {
        logger.info("Iniciando análise de confiança para todos os produtos");
        boolean sucesso = analiseDAO.calcularAnaliseConfianca();
        
        if (sucesso) {
            logger.info("Análise de confiança executada com sucesso");
        } else {
            logger.error("Falha ao executar análise de confiança");
        }
        
        return sucesso;
    }
    
    /**
     * Gera estratégias de negócio baseadas na análise de confiança
     */
    public List<String> gerarEstrategiasNegocio() {
        logger.info("Gerando estratégias de negócio baseadas na análise de confiança");
        List<String> estrategias = analiseDAO.gerarEstrategiaNegocio();
        
        logger.info("Estratégias de negócio geradas: {} produtos analisados", estrategias.size());
        return estrategias;
    }
    
    /**
     * Busca análise de confiança por produto
     */
    public Optional<AnaliseConfianca> buscarAnalisePorProduto(int produtoId) {
        return analiseDAO.buscarPorProdutoId(produtoId);
    }
    
    /**
     * Lista todas as análises de confiança
     */
    public List<AnaliseConfianca> listarTodasAnalises() {
        return analiseDAO.buscarTodas();
    }
    
    /**
     * Lista produtos com alta confiança
     */
    public List<AnaliseConfianca> listarAltaConfianca() {
        return analiseDAO.buscarAltaConfianca();
    }
    
    /**
     * Lista produtos com baixa confiança
     */
    public List<AnaliseConfianca> listarBaixaConfianca() {
        return analiseDAO.buscarBaixaConfianca();
    }
    
    /**
     * Calcula estatísticas de confiança
     */
    public EstatisticasConfianca calcularEstatisticas() {
        List<AnaliseConfianca> todasAnalises = analiseDAO.buscarTodas();
        
        if (todasAnalises.isEmpty()) {
            return new EstatisticasConfianca(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0, 0, 0);
        }
        
        BigDecimal mediaScore = todasAnalises.stream()
                .map(AnaliseConfianca::getScoreConfianca)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(todasAnalises.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal maxScore = todasAnalises.stream()
                .map(AnaliseConfianca::getScoreConfianca)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal minScore = todasAnalises.stream()
                .map(AnaliseConfianca::getScoreConfianca)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        long totalVendas = todasAnalises.stream()
                .mapToLong(AnaliseConfianca::getTotalVendas)
                .sum();
        
        long altaConfianca = todasAnalises.stream()
                .filter(a -> a.getScoreConfianca().compareTo(new BigDecimal("0.80")) >= 0)
                .count();
        
        long mediaConfianca = todasAnalises.stream()
                .filter(a -> a.getScoreConfianca().compareTo(new BigDecimal("0.70")) >= 0 && 
                           a.getScoreConfianca().compareTo(new BigDecimal("0.80")) < 0)
                .count();
        
        long baixaConfianca = todasAnalises.stream()
                .filter(a -> a.getScoreConfianca().compareTo(new BigDecimal("0.70")) < 0)
                .count();
        
        return new EstatisticasConfianca(
            todasAnalises.size(), mediaScore, maxScore, minScore, 
            totalVendas, altaConfianca, mediaConfianca, baixaConfianca
        );
    }
    
    /**
     * Gera relatório de confiança
     */
    public RelatorioConfianca gerarRelatorio() {
        EstatisticasConfianca estatisticas = calcularEstatisticas();
        List<AnaliseConfianca> altaConfianca = analiseDAO.buscarAltaConfianca();
        List<AnaliseConfianca> baixaConfianca = analiseDAO.buscarBaixaConfianca();
        List<String> estrategias = analiseDAO.gerarEstrategiaNegocio();
        
        return new RelatorioConfianca(estatisticas, altaConfianca, baixaConfianca, estrategias);
    }
    
    /**
     * Classe para estatísticas de confiança
     */
    public static class EstatisticasConfianca {
        private final int totalProdutos;
        private final BigDecimal mediaScore;
        private final BigDecimal maxScore;
        private final BigDecimal minScore;
        private final long totalVendas;
        private final long altaConfianca;
        private final long mediaConfianca;
        private final long baixaConfianca;
        
        public EstatisticasConfianca(int totalProdutos, BigDecimal mediaScore, BigDecimal maxScore, 
                                   BigDecimal minScore, long totalVendas, long altaConfianca, 
                                   long mediaConfianca, long baixaConfianca) {
            this.totalProdutos = totalProdutos;
            this.mediaScore = mediaScore;
            this.maxScore = maxScore;
            this.minScore = minScore;
            this.totalVendas = totalVendas;
            this.altaConfianca = altaConfianca;
            this.mediaConfianca = mediaConfianca;
            this.baixaConfianca = baixaConfianca;
        }
        
        // Getters
        public int getTotalProdutos() { return totalProdutos; }
        public BigDecimal getMediaScore() { return mediaScore; }
        public BigDecimal getMaxScore() { return maxScore; }
        public BigDecimal getMinScore() { return minScore; }
        public long getTotalVendas() { return totalVendas; }
        public long getAltaConfianca() { return altaConfianca; }
        public long getMediaConfianca() { return mediaConfianca; }
        public long getBaixaConfianca() { return baixaConfianca; }
        
        @Override
        public String toString() {
            return String.format("Estatísticas: %d produtos, Score médio: %.2f, Vendas totais: %d", 
                totalProdutos, mediaScore, totalVendas);
        }
    }
    
    /**
     * Classe para relatório completo de confiança
     */
    public static class RelatorioConfianca {
        private final EstatisticasConfianca estatisticas;
        private final List<AnaliseConfianca> altaConfianca;
        private final List<AnaliseConfianca> baixaConfianca;
        private final List<String> estrategias;
        
        public RelatorioConfianca(EstatisticasConfianca estatisticas, List<AnaliseConfianca> altaConfianca,
                                List<AnaliseConfianca> baixaConfianca, List<String> estrategias) {
            this.estatisticas = estatisticas;
            this.altaConfianca = altaConfianca;
            this.baixaConfianca = baixaConfianca;
            this.estrategias = estrategias;
        }
        
        // Getters
        public EstatisticasConfianca getEstatisticas() { return estatisticas; }
        public List<AnaliseConfianca> getAltaConfianca() { return altaConfianca; }
        public List<AnaliseConfianca> getBaixaConfianca() { return baixaConfianca; }
        public List<String> getEstrategias() { return estrategias; }
    }
} 