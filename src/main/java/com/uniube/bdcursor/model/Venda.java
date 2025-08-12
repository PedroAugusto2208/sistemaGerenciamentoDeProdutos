package com.uniube.bdcursor.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Venda {
    private Integer id;
    private Integer clienteId;
    private Integer produtoId;
    private Integer quantidade;
    private BigDecimal valorTotal;
    private LocalDateTime dataVenda;

    public Venda() {}

    public Venda(Integer clienteId, Integer produtoId, Integer quantidade, BigDecimal valorTotal, LocalDateTime dataVenda) {
        this.clienteId = clienteId;
        this.produtoId = produtoId;
        this.quantidade = quantidade;
        this.valorTotal = valorTotal;
        this.dataVenda = dataVenda;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
    public Integer getProdutoId() { return produtoId; }
    public void setProdutoId(Integer produtoId) { this.produtoId = produtoId; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getDataVenda() { return dataVenda; }
    public void setDataVenda(LocalDateTime dataVenda) { this.dataVenda = dataVenda; }

    @Override
    public String toString() {
        return "Venda{" +
                "id=" + id +
                ", clienteId=" + clienteId +
                ", produtoId=" + produtoId +
                ", quantidade=" + quantidade +
                ", valorTotal=" + valorTotal +
                ", dataVenda=" + dataVenda +
                '}';
    }
} 