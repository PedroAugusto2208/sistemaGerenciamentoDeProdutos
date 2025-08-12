package com.uniube.bdcursor.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utilitário para manipulação de JSON
 */
public class JsonUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        // Configurar o ObjectMapper
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    
    /**
     * Converte objeto para JSON
     */
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.error("Erro ao converter objeto para JSON: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Converte JSON para objeto
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            logger.error("Erro ao converter JSON para objeto: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Gera exemplo de JSON para produto (formato NoSQL)
     */
    public static String gerarExemploJsonProduto() {
        ProdutoExemplo produto = new ProdutoExemplo();
        produto.setId(1);
        produto.setNome("Notebook Dell Inspiron");
        produto.setDescricao("Notebook 15\" com Intel i5, 8GB RAM, 256GB SSD");
        produto.setPreco(2999.99);
        produto.setQuantidadeEstoque(15);
        produto.setCategoria("Eletrônicos");
        produto.setStatus("ativo");
        produto.setDataCadastro("2024-01-15T10:30:00");
        
        // Adicionar metadados NoSQL
        produto.setMetadata(new Metadata());
        produto.getMetadata().setVersion("1.0");
        produto.getMetadata().setCreatedBy("sistema");
        produto.getMetadata().setLastModified("2024-01-15T10:30:00");
        produto.getMetadata().setTags(new String[]{"notebook", "dell", "intel", "ssd"});
        
        // Adicionar análise de confiança
        produto.setAnaliseConfianca(new AnaliseConfiancaExemplo());
        produto.getAnaliseConfianca().setScoreConfianca(0.95);
        produto.getAnaliseConfianca().setTotalVendas(25);
        produto.getAnaliseConfianca().setMediaAvaliacao(4.5);
        produto.getAnaliseConfianca().setNivelConfianca("EXCELENTE");
        
        return toJson(produto);
    }
    
    /**
     * Classe exemplo para demonstração de JSON NoSQL
     */
    public static class ProdutoExemplo {
        private Integer id;
        private String nome;
        private String descricao;
        private Double preco;
        private Integer quantidadeEstoque;
        private String categoria;
        private String status;
        private String dataCadastro;
        private Metadata metadata;
        private AnaliseConfiancaExemplo analiseConfianca;
        
        // Getters e Setters
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
        
        public String getDescricao() { return descricao; }
        public void setDescricao(String descricao) { this.descricao = descricao; }
        
        public Double getPreco() { return preco; }
        public void setPreco(Double preco) { this.preco = preco; }
        
        public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
        public void setQuantidadeEstoque(Integer quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }
        
        public String getCategoria() { return categoria; }
        public void setCategoria(String categoria) { this.categoria = categoria; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getDataCadastro() { return dataCadastro; }
        public void setDataCadastro(String dataCadastro) { this.dataCadastro = dataCadastro; }
        
        public Metadata getMetadata() { return metadata; }
        public void setMetadata(Metadata metadata) { this.metadata = metadata; }
        
        public AnaliseConfiancaExemplo getAnaliseConfianca() { return analiseConfianca; }
        public void setAnaliseConfianca(AnaliseConfiancaExemplo analiseConfianca) { this.analiseConfianca = analiseConfianca; }
    }
    
    public static class Metadata {
        private String version;
        private String createdBy;
        private String lastModified;
        private String[] tags;
        
        // Getters e Setters
        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        
        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
        
        public String getLastModified() { return lastModified; }
        public void setLastModified(String lastModified) { this.lastModified = lastModified; }
        
        public String[] getTags() { return tags; }
        public void setTags(String[] tags) { this.tags = tags; }
    }
    
    public static class AnaliseConfiancaExemplo {
        private Double scoreConfianca;
        private Integer totalVendas;
        private Double mediaAvaliacao;
        private String nivelConfianca;
        
        // Getters e Setters
        public Double getScoreConfianca() { return scoreConfianca; }
        public void setScoreConfianca(Double scoreConfianca) { this.scoreConfianca = scoreConfianca; }
        
        public Integer getTotalVendas() { return totalVendas; }
        public void setTotalVendas(Integer totalVendas) { this.totalVendas = totalVendas; }
        
        public Double getMediaAvaliacao() { return mediaAvaliacao; }
        public void setMediaAvaliacao(Double mediaAvaliacao) { this.mediaAvaliacao = mediaAvaliacao; }
        
        public String getNivelConfianca() { return nivelConfianca; }
        public void setNivelConfianca(String nivelConfianca) { this.nivelConfianca = nivelConfianca; }
    }
} 