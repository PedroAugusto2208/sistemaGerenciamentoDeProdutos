package com.uniube.bdcursor.dao;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.AnaliseConfianca;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para operações com Análise de Confiança
 */
public class AnaliseConfiancaDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(AnaliseConfiancaDAO.class);
    private final DatabaseConfig dbConfig;
    
    public AnaliseConfiancaDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    /**
     * Executa a procedure para calcular análise de confiança
     */
    public boolean calcularAnaliseConfianca() {
        String sql = "CALL CalcularAnaliseConfianca()";
        
        try (Connection conn = dbConfig.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            boolean hasResults = stmt.execute();
            
            if (hasResults) {
                try (ResultSet rs = stmt.getResultSet()) {
                    if (rs.next()) {
                        logger.info("Análise de confiança calculada: {}", rs.getString("resultado"));
                    }
                }
            }
            
            dbConfig.commit();
            return true;
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao calcular análise de confiança: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Executa a procedure para gerar estratégia de negócio
     */
    public List<String> gerarEstrategiaNegocio() {
        String sql = "CALL GerarEstrategiaNegocio()";
        List<String> estrategias = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            boolean hasResults = stmt.execute();
            
            if (hasResults) {
                try (ResultSet rs = stmt.getResultSet()) {
                    while (rs.next()) {
                        String estrategia = String.format("Produto: %s - Estratégia: %s", 
                            rs.getString("nome"), rs.getString("estrategia"));
                        estrategias.add(estrategia);
                    }
                }
            }
            
            logger.info("Estratégias de negócio geradas: {} produtos analisados", estrategias.size());
            
        } catch (SQLException e) {
            logger.error("Erro ao gerar estratégia de negócio: {}", e.getMessage());
        }
        
        return estrategias;
    }
    
    /**
     * Busca análise de confiança por produto
     */
    public Optional<AnaliseConfianca> buscarPorProdutoId(int produtoId) {
        String sql = "SELECT * FROM analise_confianca WHERE produto_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, produtoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapperResultSetToAnaliseConfianca(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar análise de confiança por produto: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Busca todas as análises de confiança
     */
    public List<AnaliseConfianca> buscarTodas() {
        String sql = "SELECT * FROM analise_confianca ORDER BY score_confianca DESC";
        List<AnaliseConfianca> analises = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                analises.add(mapperResultSetToAnaliseConfianca(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar todas as análises de confiança: {}", e.getMessage());
        }
        
        return analises;
    }
    
    /**
     * Busca produtos com alta confiança
     */
    public List<AnaliseConfianca> buscarAltaConfianca() {
        String sql = "SELECT * FROM analise_confianca WHERE score_confianca >= 0.80 ORDER BY score_confianca DESC";
        List<AnaliseConfianca> analises = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                analises.add(mapperResultSetToAnaliseConfianca(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar produtos com alta confiança: {}", e.getMessage());
        }
        
        return analises;
    }
    
    /**
     * Busca produtos com baixa confiança
     */
    public List<AnaliseConfianca> buscarBaixaConfianca() {
        String sql = "SELECT * FROM analise_confianca WHERE score_confianca < 0.70 ORDER BY score_confianca ASC";
        List<AnaliseConfianca> analises = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                analises.add(mapperResultSetToAnaliseConfianca(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar produtos com baixa confiança: {}", e.getMessage());
        }
        
        return analises;
    }
    
    /**
     * Insere uma nova análise de confiança
     */
    public boolean inserir(AnaliseConfianca analise) {
        String sql = "INSERT INTO analise_confianca (produto_id, score_confianca, total_vendas, media_avaliacao) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, analise.getProdutoId());
            stmt.setBigDecimal(2, analise.getScoreConfianca());
            stmt.setInt(3, analise.getTotalVendas());
            stmt.setBigDecimal(4, analise.getMediaAvaliacao());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        analise.setId(rs.getInt(1));
                    }
                }
                
                dbConfig.commit();
                logger.info("Análise de confiança inserida com sucesso para produto ID: {}", analise.getProdutoId());
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao inserir análise de confiança: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Atualiza uma análise de confiança
     */
    public boolean atualizar(AnaliseConfianca analise) {
        String sql = "UPDATE analise_confianca SET score_confianca = ?, total_vendas = ?, media_avaliacao = ? WHERE produto_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, analise.getScoreConfianca());
            stmt.setInt(2, analise.getTotalVendas());
            stmt.setBigDecimal(3, analise.getMediaAvaliacao());
            stmt.setInt(4, analise.getProdutoId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                dbConfig.commit();
                logger.info("Análise de confiança atualizada com sucesso para produto ID: {}", analise.getProdutoId());
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao atualizar análise de confiança: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove análise de confiança por produto
     */
    public boolean removerPorProduto(int produtoId) {
        String sql = "DELETE FROM analise_confianca WHERE produto_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, produtoId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                dbConfig.commit();
                logger.info("Análise de confiança removida com sucesso para produto ID: {}", produtoId);
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao remover análise de confiança: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Mapeia ResultSet para objeto AnaliseConfianca
     */
    private AnaliseConfianca mapperResultSetToAnaliseConfianca(ResultSet rs) throws SQLException {
        AnaliseConfianca analise = new AnaliseConfianca();
        analise.setId(rs.getInt("id"));
        analise.setProdutoId(rs.getInt("produto_id"));
        analise.setScoreConfianca(rs.getBigDecimal("score_confianca"));
        analise.setTotalVendas(rs.getInt("total_vendas"));
        analise.setMediaAvaliacao(rs.getBigDecimal("media_avaliacao"));
        
        Timestamp dataAnalise = rs.getTimestamp("data_analise");
        if (dataAnalise != null) {
            analise.setDataAnalise(dataAnalise.toLocalDateTime());
        }
        
        return analise;
    }
} 