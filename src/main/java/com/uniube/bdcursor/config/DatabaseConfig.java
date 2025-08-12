package com.uniube.bdcursor.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe de configuração para conexão com o banco de dados MySQL
 */
public class DatabaseConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    
    // Configurações do banco de dados
    private static final String URL = "jdbc:mysql://localhost:3306/bd_cursor?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "developer";
    private static final String PASSWORD = "2208"; 
    
    private static DatabaseConfig instance;
    private Connection connection;
    
    private DatabaseConfig() {
        try {
            // Carregar o driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("Driver MySQL carregado com sucesso");
        } catch (ClassNotFoundException e) {
            logger.error("Erro ao carregar driver MySQL: " + e.getMessage());
            throw new RuntimeException("Driver MySQL não encontrado", e);
        }
    }
    
    /**
     * Obtém a instância singleton da configuração
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
    
    /**
     * Obtém uma conexão com o banco de dados
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(false); // Desabilitar auto-commit para controle manual
                logger.info("Conexão com banco de dados estabelecida");
            } catch (SQLException e) {
                logger.error("Erro ao conectar com banco de dados: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }
    
    /**
     * Fecha a conexão com o banco de dados
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Conexão com banco de dados fechada");
            } catch (SQLException e) {
                logger.error("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }
    
    /**
     * Executa commit na transação atual
     */
    public void commit() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.commit();
            logger.info("Commit executado com sucesso");
        }
    }
    
    /**
     * Executa rollback na transação atual
     */
    public void rollback() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.rollback();
            logger.info("Rollback executado com sucesso");
        }
    }
    
    /**
     * Testa a conexão com o banco de dados
     */
    public boolean testConnection() {
        try (Connection testConn = getConnection()) {
            return testConn != null && !testConn.isClosed();
        } catch (SQLException e) {
            logger.error("Erro ao testar conexão: " + e.getMessage());
            return false;
        }
    }
} 