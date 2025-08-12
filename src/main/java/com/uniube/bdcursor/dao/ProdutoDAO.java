package com.uniube.bdcursor.dao;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.Produto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para operações com Produtos
 */
public class ProdutoDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(ProdutoDAO.class);
    private final DatabaseConfig dbConfig;
    
    public ProdutoDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    /**
     * Insere um novo produto (CREATE)
     */
    public boolean inserir(Produto produto) {
        String sql = "INSERT INTO produtos (nome, descricao, preco, quantidade_estoque, categoria) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setBigDecimal(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidadeEstoque());
            stmt.setString(5, produto.getCategoria());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obter o ID gerado
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        produto.setId(rs.getInt(1));
                    }
                }
                
                dbConfig.commit();
                logger.info("Produto inserido com sucesso: {}", produto.getNome());
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao inserir produto: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca um produto por ID (READ)
     */
    public Optional<Produto> buscarPorId(int id) {
        String sql = "SELECT * FROM produtos WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapperResultSetToProduto(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar produto por ID: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Busca todos os produtos (READ)
     */
    public List<Produto> buscarTodos() {
        String sql = "SELECT * FROM produtos WHERE status = 'ativo' ORDER BY nome";
        List<Produto> produtos = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                produtos.add(mapperResultSetToProduto(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar todos os produtos: {}", e.getMessage());
        }
        
        return produtos;
    }
    
    /**
     * Busca produtos por categoria (READ)
     */
    public List<Produto> buscarPorCategoria(String categoria) {
        String sql = "SELECT * FROM produtos WHERE categoria = ? AND status = 'ativo' ORDER BY nome";
        List<Produto> produtos = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produtos.add(mapperResultSetToProduto(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar produtos por categoria: {}", e.getMessage());
        }
        
        return produtos;
    }
    
    /**
     * Atualiza um produto (UPDATE)
     */
    public boolean atualizar(Produto produto) {
        String sql = "UPDATE produtos SET nome = ?, descricao = ?, preco = ?, quantidade_estoque = ?, categoria = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setBigDecimal(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidadeEstoque());
            stmt.setString(5, produto.getCategoria());
            stmt.setInt(6, produto.getId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                dbConfig.commit();
                logger.info("Produto atualizado com sucesso: {}", produto.getNome());
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao atualizar produto: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove um produto (DELETE) - Agora DELETE real
     */
    public boolean remover(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                dbConfig.commit();
                logger.info("Produto removido fisicamente do banco. ID: {}", id);
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao remover produto: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Atualiza o estoque de um produto
     */
    public boolean atualizarEstoque(int produtoId, int quantidade) {
        String sql = "UPDATE produtos SET quantidade_estoque = quantidade_estoque + ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantidade);
            stmt.setInt(2, produtoId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                dbConfig.commit();
                logger.info("Estoque atualizado com sucesso. Produto ID: {}, Quantidade: {}", produtoId, quantidade);
                return true;
            }
            
        } catch (SQLException e) {
            try {
                dbConfig.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Erro no rollback: {}", rollbackEx.getMessage());
            }
            logger.error("Erro ao atualizar estoque: {}", e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca produtos com estoque baixo
     */
    public List<Produto> buscarComEstoqueBaixo(int limiteMinimo) {
        String sql = "SELECT * FROM produtos WHERE quantidade_estoque <= ? AND status = 'ativo' ORDER BY quantidade_estoque";
        List<Produto> produtos = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limiteMinimo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produtos.add(mapperResultSetToProduto(rs));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Erro ao buscar produtos com estoque baixo: {}", e.getMessage());
        }
        
        return produtos;
    }
    
    /**
     * Remove todos os produtos inativos do banco (DELETE real)
     */
    public void removerTodosInativos() {
        String sql = "DELETE FROM produtos WHERE status = 'inativo'";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                dbConfig.commit();
                logger.info("{} produtos inativos removidos fisicamente do banco.", rows);
            }
        } catch (SQLException e) {
            try { dbConfig.rollback(); } catch (SQLException ex) {}
            logger.error("Erro ao remover produtos inativos: {}", e.getMessage());
        }
    }
    
    /**
     * Mapeia ResultSet para objeto Produto
     */
    private Produto mapperResultSetToProduto(ResultSet rs) throws SQLException {
        Produto produto = new Produto();
        produto.setId(rs.getInt("id"));
        produto.setNome(rs.getString("nome"));
        produto.setDescricao(rs.getString("descricao"));
        produto.setPreco(rs.getBigDecimal("preco"));
        produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
        produto.setCategoria(rs.getString("categoria"));
        produto.setStatus(rs.getString("status"));
        
        Timestamp dataCadastro = rs.getTimestamp("data_cadastro");
        if (dataCadastro != null) {
            produto.setDataCadastro(dataCadastro.toLocalDateTime());
        }
        
        return produto;
    }
} 