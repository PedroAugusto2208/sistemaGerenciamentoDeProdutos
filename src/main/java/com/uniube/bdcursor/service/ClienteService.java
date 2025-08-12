package com.uniube.bdcursor.service;

import com.uniube.bdcursor.dao.ClienteDAO;
import com.uniube.bdcursor.model.Cliente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class ClienteService {
    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);
    private final ClienteDAO clienteDAO;

    public ClienteService() {
        this.clienteDAO = new ClienteDAO();
    }

    public boolean cadastrarCliente(Cliente cliente) {
        if (!validarCliente(cliente)) {
            return false;
        }
        return clienteDAO.inserir(cliente);
    }

    public Optional<Cliente> buscarClientePorId(int id) {
        return clienteDAO.buscarPorId(id);
    }

    public List<Cliente> listarTodosClientes() {
        return clienteDAO.buscarTodos();
    }

    public boolean atualizarCliente(Cliente cliente) {
        if (!validarCliente(cliente)) {
            return false;
        }
        return clienteDAO.atualizar(cliente);
    }

    public boolean removerCliente(int id) {
        return clienteDAO.remover(id);
    }

    private boolean validarCliente(Cliente cliente) {
        if (cliente == null) {
            logger.error("Cliente não pode ser nulo");
            return false;
        }
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            logger.error("Nome do cliente é obrigatório");
            return false;
        }
        if (cliente.getCpf() == null || cliente.getCpf().trim().isEmpty()) {
            logger.error("CPF do cliente é obrigatório");
            return false;
        }
        // Outras validações podem ser adicionadas aqui
        return true;
    }
} 