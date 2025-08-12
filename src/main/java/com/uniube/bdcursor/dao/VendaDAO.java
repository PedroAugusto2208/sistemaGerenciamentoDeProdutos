package com.uniube.bdcursor.dao;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.Venda;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VendaDAO {
    private static final Logger logger = LoggerFactory.getLogger(VendaDAO.class);
    private final DatabaseConfig dbConfig;

    public VendaDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    public boolean inserir(Venda venda) {
        String sql = "INSERT INTO vendas (cliente_id, produto_id, quantidade, valor_total, data_venda) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, venda.getClienteId());
            stmt.setInt(2, venda.getProdutoId());
            stmt.setInt(3, venda.getQuantidade());
            stmt.setBigDecimal(4, venda.getValorTotal());
            stmt.setTimestamp(5, Timestamp.valueOf(venda.getDataVenda()));
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        venda.setId(rs.getInt(1));
                    }
                }
                dbConfig.commit();
                logger.info("Venda registrada com sucesso. ID: {}", venda.getId());
                return true;
            }
        } catch (SQLException e) {
            try { dbConfig.rollback(); } catch (SQLException ex) {}
            logger.error("Erro ao registrar venda: {}", e.getMessage());
        }
        return false;
    }

    public Optional<Venda> buscarPorId(int id) {
        String sql = "SELECT * FROM vendas WHERE id = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapperResultSetToVenda(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar venda por ID: {}", e.getMessage());
        }
        return Optional.empty();
    }

    public List<Venda> buscarTodas() {
        String sql = "SELECT * FROM vendas ORDER BY data_venda DESC";
        List<Venda> vendas = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                vendas.add(mapperResultSetToVenda(rs));
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar todas as vendas: {}", e.getMessage());
        }
        return vendas;
    }

    public List<Venda> buscarPorCliente(int clienteId) {
        String sql = "SELECT * FROM vendas WHERE cliente_id = ? ORDER BY data_venda DESC";
        List<Venda> vendas = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    vendas.add(mapperResultSetToVenda(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar vendas por cliente: {}", e.getMessage());
        }
        return vendas;
    }

    private Venda mapperResultSetToVenda(ResultSet rs) throws SQLException {
        Venda venda = new Venda();
        venda.setId(rs.getInt("id"));
        venda.setClienteId(rs.getInt("cliente_id"));
        venda.setProdutoId(rs.getInt("produto_id"));
        venda.setQuantidade(rs.getInt("quantidade"));
        venda.setValorTotal(rs.getBigDecimal("valor_total"));
        Timestamp dataVenda = rs.getTimestamp("data_venda");
        if (dataVenda != null) {
            venda.setDataVenda(dataVenda.toLocalDateTime());
        }
        return venda;
    }
} 