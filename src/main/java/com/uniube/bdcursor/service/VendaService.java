package com.uniube.bdcursor.service;

import com.uniube.bdcursor.dao.VendaDAO;
import com.uniube.bdcursor.model.Venda;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class VendaService {
    private static final Logger logger = LoggerFactory.getLogger(VendaService.class);
    private final VendaDAO vendaDAO;

    public VendaService() {
        this.vendaDAO = new VendaDAO();
    }

    public boolean registrarVenda(Venda venda) {
        if (!validarVenda(venda)) {
            return false;
        }
        return vendaDAO.inserir(venda);
    }

    public Optional<Venda> buscarVendaPorId(int id) {
        return vendaDAO.buscarPorId(id);
    }

    public List<Venda> listarTodasVendas() {
        return vendaDAO.buscarTodas();
    }

    public List<Venda> listarVendasPorCliente(int clienteId) {
        return vendaDAO.buscarPorCliente(clienteId);
    }

    private boolean validarVenda(Venda venda) {
        if (venda == null) {
            logger.error("Venda não pode ser nula");
            return false;
        }
        if (venda.getClienteId() == null || venda.getProdutoId() == null) {
            logger.error("Cliente e Produto são obrigatórios na venda");
            return false;
        }
        if (venda.getQuantidade() == null || venda.getQuantidade() <= 0) {
            logger.error("Quantidade deve ser maior que zero");
            return false;
        }
        if (venda.getValorTotal() == null || venda.getValorTotal().doubleValue() <= 0) {
            logger.error("Valor total deve ser maior que zero");
            return false;
        }
        return true;
    }
} 