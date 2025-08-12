package com.uniube.bdcursor.dao;

import com.uniube.bdcursor.config.DatabaseConfig;
import com.uniube.bdcursor.model.Cliente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO {
    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);
    private final DatabaseConfig dbConfig;

    public ClienteDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    public boolean inserir(Cliente cliente) {
        String sql = "INSERT INTO clientes (nome, cpf, telefone, email, endereco, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, cliente.getEmail());
            stmt.setString(5, cliente.getEndereco());
            stmt.setString(6, cliente.getStatus());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        cliente.setId(rs.getInt(1));
                    }
                }
                dbConfig.commit();
                logger.info("Cliente inserido com sucesso: {}", cliente.getNome());
                return true;
            }
        } catch (SQLException e) {
            try { dbConfig.rollback(); } catch (SQLException ex) {}
            logger.error("Erro ao inserir cliente: {}", e.getMessage());
        }
        return false;
    }

    public Optional<Cliente> buscarPorId(int id) {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapperResultSetToCliente(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar cliente por ID: {}", e.getMessage());
        }
        return Optional.empty();
    }

    public List<Cliente> buscarTodos() {
        String sql = "SELECT * FROM clientes WHERE status = 'ativo' ORDER BY nome";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapperResultSetToCliente(rs));
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar todos os clientes: {}", e.getMessage());
        }
        return clientes;
    }

    public boolean atualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nome = ?, cpf = ?, telefone = ?, email = ?, endereco = ?, status = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, cliente.getEmail());
            stmt.setString(5, cliente.getEndereco());
            stmt.setString(6, cliente.getStatus());
            stmt.setInt(7, cliente.getId());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                dbConfig.commit();
                logger.info("Cliente atualizado com sucesso: {}", cliente.getNome());
                return true;
            }
        } catch (SQLException e) {
            try { dbConfig.rollback(); } catch (SQLException ex) {}
            logger.error("Erro ao atualizar cliente: {}", e.getMessage());
        }
        return false;
    }

    public boolean remover(int id) {
        String sql = "UPDATE clientes SET status = 'inativo' WHERE id = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                dbConfig.commit();
                logger.info("Cliente removido (inativado). ID: {}", id);
                return true;
            }
        } catch (SQLException e) {
            try { dbConfig.rollback(); } catch (SQLException ex) {}
            logger.error("Erro ao remover cliente: {}", e.getMessage());
        }
        return false;
    }

    private Cliente mapperResultSetToCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("id"));
        cliente.setNome(rs.getString("nome"));
        cliente.setCpf(rs.getString("cpf"));
        cliente.setTelefone(rs.getString("telefone"));
        cliente.setEmail(rs.getString("email"));
        cliente.setEndereco(rs.getString("endereco"));
        cliente.setStatus(rs.getString("status"));
        return cliente;
    }
} 