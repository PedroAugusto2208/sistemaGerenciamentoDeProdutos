package com.uniube.bdcursor.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Classe modelo para Análise de Confiança
 */
public class AnaliseConfianca {
    
    @JsonProperty("id")
    private Integer id;
    
    @JsonProperty("produto_id")
    private Integer produtoId;
    
    @JsonProperty("score_confianca")
    private BigDecimal scoreConfianca;
    
    @JsonProperty("total_vendas")
    private Integer totalVendas;
    
    @JsonProperty("media_avaliacao")
    private BigDecimal mediaAvaliacao;
    
    @JsonProperty("data_analise")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dataAnalise;
    
    // Construtores
    public AnaliseConfianca() {}
    
    public AnaliseConfianca(Integer produtoId, BigDecimal scoreConfianca, Integer totalVendas, BigDecimal mediaAvaliacao) {
        this.produtoId = produtoId;
        this.scoreConfianca = scoreConfianca;
        this.totalVendas = totalVendas;
        this.mediaAvaliacao = mediaAvaliacao;
    }
    
    // Getters e Setters
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getProdutoId() {
        return produtoId;
    }
    
    public void setProdutoId(Integer produtoId) {
        this.produtoId = produtoId;
    }
    
    public BigDecimal getScoreConfianca() {
        return scoreConfianca;
    }
    
    public void setScoreConfianca(BigDecimal scoreConfianca) {
        this.scoreConfianca = scoreConfianca;
    }
    
    public Integer getTotalVendas() {
        return totalVendas;
    }
    
    public void setTotalVendas(Integer totalVendas) {
        this.totalVendas = totalVendas;
    }
    
    public BigDecimal getMediaAvaliacao() {
        return mediaAvaliacao;
    }
    
    public void setMediaAvaliacao(BigDecimal mediaAvaliacao) {
        this.mediaAvaliacao = mediaAvaliacao;
    }
    
    public LocalDateTime getDataAnalise() {
        return dataAnalise;
    }
    
    public void setDataAnalise(LocalDateTime dataAnalise) {
        this.dataAnalise = dataAnalise;
    }
    
    /**
     * Obtém o nível de confiança baseado no score
     */
    public String getNivelConfianca() {
        if (scoreConfianca == null) {
            return "NÃO AVALIADO";
        }
        
        if (scoreConfianca.compareTo(new BigDecimal("0.90")) >= 0) {
            return "EXCELENTE";
        } else if (scoreConfianca.compareTo(new BigDecimal("0.80")) >= 0) {
            return "BOM";
        } else if (scoreConfianca.compareTo(new BigDecimal("0.70")) >= 0) {
            return "REGULAR";
        } else {
            return "BAIXO";
        }
    }
    
    @Override
    public String toString() {
        return "AnaliseConfianca{" +
                "id=" + id +
                ", produtoId=" + produtoId +
                ", scoreConfianca=" + scoreConfianca +
                ", totalVendas=" + totalVendas +
                ", mediaAvaliacao=" + mediaAvaliacao +
                ", dataAnalise=" + dataAnalise +
                ", nivelConfianca=" + getNivelConfianca() +
                '}';
    }
} 