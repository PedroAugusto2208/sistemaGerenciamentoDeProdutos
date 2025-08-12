package com.uniube.bdcursor.gui;

import com.uniube.bdcursor.model.Produto;
import com.uniube.bdcursor.service.ProdutoService;
import com.uniube.bdcursor.service.AnaliseConfiancaService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.uniube.bdcursor.model.Cliente;
import com.uniube.bdcursor.model.Venda;
import com.uniube.bdcursor.service.ClienteService;
import com.uniube.bdcursor.service.VendaService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SistemaGerenciamentoGUI extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(SistemaGerenciamentoGUI.class);
    
    private ProdutoService produtoService;
    private AnaliseConfiancaService analiseService;
    private ClienteService clienteService;
    private VendaService vendaService;
    
    // Componentes da interface
    private TextField txtId, txtNome, txtDescricao, txtPreco, txtQuantidade, txtCategoria;
    private TableView<Produto> tabelaProdutos;
    private ObservableList<Produto> listaProdutos;
    private TextArea txtLog;
    private Label lblStatus;
    
    // Componentes da interface para clientes
    private TextField txtClienteId, txtClienteNome, txtClienteCpf, txtClienteTelefone, txtClienteEmail, txtClienteEndereco;
    private TableView<Cliente> tabelaClientes;
    private ObservableList<Cliente> listaClientes;

    // Componentes da interface para vendas
    private TextField txtVendaId, txtVendaQuantidade, txtVendaValorTotal;
    private ComboBox<Cliente> cbVendaCliente;
    private ComboBox<Produto> cbVendaProduto;
    private TableView<Venda> tabelaVendas;
    private ObservableList<Venda> listaVendas;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Inicializar serviços
            produtoService = new ProdutoService();
            analiseService = new AnaliseConfiancaService();
            clienteService = new ClienteService();
            vendaService = new VendaService();
            
            // Configurar janela principal
            primaryStage.setTitle("Sistema de Gerenciamento - BD Cursor");
            // Tamanho inicial confortável
            primaryStage.setWidth(1000);
            primaryStage.setHeight(700);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            // Centralizar janela ao abrir
            primaryStage.centerOnScreen();
            // Permitir redimensionamento
            primaryStage.setResizable(true);
            
            // Criar layout principal com abas
            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            
            Tab tabProdutos = new Tab("Produtos");
            tabProdutos.setContent(criarAbaProdutos());
            Tab tabClientes = new Tab("Clientes");
            tabClientes.setContent(criarAbaClientes());
            Tab tabVendas = new Tab("Vendas");
            tabVendas.setContent(criarAbaVendas());
            
            tabPane.getTabs().addAll(tabProdutos, tabClientes, tabVendas);
            
            BorderPane layoutPrincipal = new BorderPane();
            criarCabecalho(layoutPrincipal);
            layoutPrincipal.setCenter(tabPane);
            criarLog(layoutPrincipal);
            
            // Configurar cena
            Scene scene = new Scene(layoutPrincipal);
            primaryStage.setScene(scene);
            
            // Carregar dados iniciais
            carregarProdutos();
            carregarClientes();
            carregarVendas();
            
            // Mostrar janela
            primaryStage.show();
            // Centralizar após mostrar (garante centralização em alguns sistemas)
            primaryStage.centerOnScreen();
            
            log("Interface gráfica iniciada com sucesso!");
            
        } catch (Exception e) {
            logger.error("Erro ao iniciar interface gráfica", e);
            mostrarErro("Erro ao iniciar aplicação", e.getMessage());
        }
    }
    
    private void criarCabecalho(BorderPane layout) {
        VBox cabecalho = new VBox(10);
        cabecalho.setAlignment(Pos.CENTER);
        cabecalho.setPadding(new Insets(20));
        cabecalho.setStyle("-fx-background-color: linear-gradient(to right, #2c3e50, #3498db);");
        
        Label titulo = new Label("SISTEMA DE GERENCIAMENTO DE PRODUTOS");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: white;");
        
        Label subtitulo = new Label("BD Cursor - Interface Gráfica");
        subtitulo.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitulo.setStyle("-fx-text-fill: #ecf0f1;");
        
        lblStatus = new Label("Status: Conectado");
        lblStatus.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        lblStatus.setStyle("-fx-text-fill: #2ecc71;");
        
        cabecalho.getChildren().addAll(titulo, subtitulo, lblStatus);
        layout.setTop(cabecalho);
    }
    
    private void criarFormulario(BorderPane layout) {
        VBox formulario = new VBox(15);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");
        
        Label tituloForm = new Label("Dados do Produto");
        tituloForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // Criar campos
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);
        
        txtId = new TextField();
        txtId.setPromptText("ID (automático)");
        txtId.setEditable(false);
        txtId.setStyle("-fx-background-color: #e9ecef;");
        
        txtNome = new TextField();
        txtNome.setPromptText("Nome do produto");
        
        txtDescricao = new TextField();
        txtDescricao.setPromptText("Descrição");
        
        txtPreco = new TextField();
        txtPreco.setPromptText("Preço (R$)");
        
        txtQuantidade = new TextField();
        txtQuantidade.setPromptText("Quantidade em estoque");
        
        txtCategoria = new TextField();
        txtCategoria.setPromptText("Categoria");
        
        // Adicionar campos ao grid
        grid.add(new Label("ID:"), 0, 0);
        grid.add(txtId, 1, 0);
        grid.add(new Label("Nome:"), 0, 1);
        grid.add(txtNome, 1, 1);
        grid.add(new Label("Descrição:"), 0, 2);
        grid.add(txtDescricao, 1, 2);
        grid.add(new Label("Preço:"), 0, 3);
        grid.add(txtPreco, 1, 3);
        grid.add(new Label("Quantidade:"), 0, 4);
        grid.add(txtQuantidade, 1, 4);
        grid.add(new Label("Categoria:"), 0, 5);
        grid.add(txtCategoria, 1, 5);
        
        formulario.getChildren().addAll(tituloForm, grid);
        layout.setLeft(formulario);
    }
    
    private void criarTabela(BorderPane layout) {
        VBox containerTabela = new VBox(10);
        containerTabela.setPadding(new Insets(20));
        
        Label tituloTabela = new Label("Produtos Cadastrados");
        tituloTabela.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // Criar tabela
        tabelaProdutos = new TableView<>();
        tabelaProdutos.setEditable(false);
        tabelaProdutos.setPrefHeight(400);
        
        // Criar colunas
        TableColumn<Produto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);
        
        TableColumn<Produto, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(200);
        
        TableColumn<Produto, String> colDescricao = new TableColumn<>("Descrição");
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colDescricao.setPrefWidth(250);
        
        TableColumn<Produto, BigDecimal> colPreco = new TableColumn<>("Preço");
        colPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));
        colPreco.setPrefWidth(100);
        
        TableColumn<Produto, Integer> colQuantidade = new TableColumn<>("Estoque");
        colQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidadeEstoque"));
        colQuantidade.setPrefWidth(80);
        
        TableColumn<Produto, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(120);
        
        TableColumn<Produto, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(80);
        
        tabelaProdutos.getColumns().addAll(colId, colNome, colDescricao, colPreco, colQuantidade, colCategoria, colStatus);
        
        // Configurar seleção
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                carregarProdutoNoFormulario(newSelection);
            }
        });
        
        containerTabela.getChildren().addAll(tituloTabela, tabelaProdutos);
        layout.setCenter(containerTabela);
    }
    
    private void criarBotoes(BorderPane layout) {
        VBox botoes = new VBox(10);
        botoes.setPadding(new Insets(20));
        botoes.setAlignment(Pos.CENTER);
        botoes.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");
        
        Label tituloBotoes = new Label("Operações");
        tituloBotoes.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        Button btnNovo = new Button("Novo Produto");
        btnNovo.setPrefWidth(150);
        btnNovo.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        btnNovo.setOnAction(e -> novoProduto());
        
        Button btnSalvar = new Button("Salvar");
        btnSalvar.setPrefWidth(150);
        btnSalvar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> salvarProduto());
        
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setPrefWidth(150);
        btnAtualizar.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black;");
        btnAtualizar.setOnAction(e -> atualizarProduto());
        
        Button btnExcluir = new Button("Excluir");
        btnExcluir.setPrefWidth(150);
        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnExcluir.setOnAction(e -> excluirProduto());
        
        Button btnBuscar = new Button("Buscar por ID");
        btnBuscar.setPrefWidth(150);
        btnBuscar.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white;");
        btnBuscar.setOnAction(e -> buscarProduto());
        
        Button btnAnalisar = new Button("Análise de Confiança");
        btnAnalisar.setPrefWidth(150);
        btnAnalisar.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white;");
        btnAnalisar.setOnAction(e -> executarAnaliseConfianca());
        
        Button btnLimpar = new Button("Limpar Formulário");
        btnLimpar.setPrefWidth(150);
        btnLimpar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
        btnLimpar.setOnAction(e -> limparFormulario());
        
        botoes.getChildren().addAll(tituloBotoes, btnNovo, btnSalvar, btnAtualizar, btnExcluir, btnBuscar, btnAnalisar, btnLimpar);
        layout.setRight(botoes);
    }
    
    private void criarLog(BorderPane layout) {
        VBox containerLog = new VBox(10);
        containerLog.setPadding(new Insets(20));
        
        Label tituloLog = new Label("Log de Operações");
        tituloLog.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        txtLog = new TextArea();
        txtLog.setPrefHeight(150);
        txtLog.setEditable(false);
        txtLog.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 11;");
        
        Button btnLimparLog = new Button("Limpar Log");
        btnLimparLog.setOnAction(e -> txtLog.clear());
        
        containerLog.getChildren().addAll(tituloLog, txtLog, btnLimparLog);
        layout.setBottom(containerLog);
    }
    
    private void carregarProdutos() {
        try {
            List<Produto> produtos = produtoService.listarTodosProdutos();
            listaProdutos = FXCollections.observableArrayList(produtos);
            tabelaProdutos.setItems(listaProdutos);
            log("Produtos carregados: " + produtos.size() + " registros");
        } catch (Exception e) {
            logger.error("Erro ao carregar produtos", e);
            mostrarErro("Erro ao carregar produtos", e.getMessage());
        }
    }
    
    private void carregarProdutoNoFormulario(Produto produto) {
        txtId.setText(String.valueOf(produto.getId()));
        txtNome.setText(produto.getNome());
        txtDescricao.setText(produto.getDescricao());
        txtPreco.setText(String.valueOf(produto.getPreco()));
        txtQuantidade.setText(String.valueOf(produto.getQuantidadeEstoque()));
        txtCategoria.setText(produto.getCategoria());
        log("Produto selecionado: " + produto.getNome());
    }
    
    private void novoProduto() {
        limparFormulario();
        txtId.setText("Novo");
        log("Preparando para inserir novo produto");
    }
    
    private void salvarProduto() {
        try {
            if (!validarFormulario()) return;
            
            Produto produto = criarProdutoDoFormulario();
            boolean sucesso = produtoService.cadastrarProduto(produto);
            
            if (sucesso) {
                log("Produto inserido com sucesso: " + produto.getNome());
                carregarProdutos();
                limparFormulario();
            } else {
                mostrarErro("Erro", "Falha ao inserir produto. Verifique os dados.");
            }
            
        } catch (Exception e) {
            logger.error("Erro ao salvar produto", e);
            mostrarErro("Erro ao salvar produto", e.getMessage());
        }
    }
    
    private void atualizarProduto() {
        try {
            if (!validarFormulario()) return;
            
            String idText = txtId.getText();
            if (idText.equals("Novo") || idText.isEmpty()) {
                mostrarErro("Erro", "Selecione um produto para atualizar");
                return;
            }
            
            int id = Integer.parseInt(idText);
            Produto produto = criarProdutoDoFormulario();
            produto.setId(id);
            
            boolean sucesso = produtoService.atualizarProduto(produto);
            
            if (sucesso) {
                log("Produto atualizado com sucesso: " + produto.getNome());
                carregarProdutos();
                limparFormulario();
            } else {
                mostrarErro("Erro", "Falha ao atualizar produto. Verifique os dados.");
            }
            
        } catch (Exception e) {
            logger.error("Erro ao atualizar produto", e);
            mostrarErro("Erro ao atualizar produto", e.getMessage());
        }
    }
    
    private void excluirProduto() {
        try {
            String idText = txtId.getText();
            if (idText.equals("Novo") || idText.isEmpty()) {
                mostrarErro("Erro", "Selecione um produto para excluir");
                return;
            }
            
            int id = Integer.parseInt(idText);
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Exclusão");
            alert.setHeaderText("Excluir Produto");
            alert.setContentText("Tem certeza que deseja excluir o produto ID " + id + "?");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean sucesso = produtoService.removerProduto(id);
                if (sucesso) {
                    log("Produto excluído com sucesso: ID " + id);
                    carregarProdutos();
                    limparFormulario();
                } else {
                    // Verifica se o produto ainda existe
                    if (produtoService.buscarProdutoPorId(id).isEmpty()) {
                        mostrarErro("Produto já removido", "Este produto já foi removido do banco de dados.");
                    } else {
                        mostrarErro("Erro", "Falha ao excluir produto.");
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("Erro ao excluir produto", e);
            mostrarErro("Erro ao excluir produto", e.getMessage());
        }
    }
    
    private void buscarProduto() {
        try {
            String idText = txtId.getText();
            if (idText.isEmpty() || idText.equals("Novo")) {
                mostrarErro("Erro", "Digite um ID válido para buscar");
                return;
            }
            
            int id = Integer.parseInt(idText);
            Optional<Produto> produtoOpt = produtoService.buscarProdutoPorId(id);
            
            if (produtoOpt.isPresent()) {
                Produto produto = produtoOpt.get();
                carregarProdutoNoFormulario(produto);
                log("Produto encontrado: " + produto.getNome());
            } else {
                log("Produto não encontrado com ID: " + id);
                mostrarErro("Produto não encontrado", "Nenhum produto encontrado com ID " + id);
            }
            
        } catch (NumberFormatException e) {
            mostrarErro("Erro", "ID deve ser um número válido");
        } catch (Exception e) {
            logger.error("Erro ao buscar produto", e);
            mostrarErro("Erro ao buscar produto", e.getMessage());
        }
    }
    
    private void executarAnaliseConfianca() {
        try {
            log("Executando análise de confiança...");
            analiseService.executarAnaliseConfianca();
            log("Análise de confiança executada com sucesso!");
            
            // Recarregar produtos para mostrar dados atualizados
            carregarProdutos();
            
        } catch (Exception e) {
            logger.error("Erro ao executar análise de confiança", e);
            mostrarErro("Erro na análise de confiança", e.getMessage());
        }
    }
    
    private void limparFormulario() {
        txtId.clear();
        txtNome.clear();
        txtDescricao.clear();
        txtPreco.clear();
        txtQuantidade.clear();
        txtCategoria.clear();
        tabelaProdutos.getSelectionModel().clearSelection();
        log("Formulário limpo");
    }
    
    private boolean validarFormulario() {
        if (txtNome.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Nome é obrigatório");
            return false;
        }
        if (txtPreco.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Preço é obrigatório");
            return false;
        }
        if (txtQuantidade.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Quantidade é obrigatória");
            return false;
        }
        if (txtCategoria.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Categoria é obrigatória");
            return false;
        }
        
        try {
            new BigDecimal(txtPreco.getText());
            Integer.parseInt(txtQuantidade.getText());
        } catch (NumberFormatException e) {
            mostrarErro("Erro", "Preço e quantidade devem ser números válidos");
            return false;
        }
        
        return true;
    }
    
    private Produto criarProdutoDoFormulario() {
        Produto produto = new Produto();
        produto.setNome(txtNome.getText().trim());
        produto.setDescricao(txtDescricao.getText().trim());
        produto.setPreco(new BigDecimal(txtPreco.getText()));
        produto.setQuantidadeEstoque(Integer.parseInt(txtQuantidade.getText()));
        produto.setCategoria(txtCategoria.getText().trim());
        produto.setStatus("ativo");
        return produto;
    }
    
    private void log(String mensagem) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        String logMessage = "[" + timestamp + "] " + mensagem + "\n";
        txtLog.appendText(logMessage);
        logger.info(mensagem);
    }
    
    private void mostrarErro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
        log("ERRO: " + mensagem);
    }
    
    // ABA PRODUTOS
    private VBox criarAbaProdutos() {
        VBox aba = new VBox(10);
        aba.setPadding(new Insets(10));
        aba.setAlignment(Pos.TOP_CENTER);
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));
        criarFormulario(layout);
        criarTabela(layout);
        criarBotoes(layout);
        // Limitar largura do formulário
        if (layout.getLeft() != null) {
            ((VBox) layout.getLeft()).setMaxWidth(350);
        }
        aba.getChildren().add(layout);
        return aba;
    }
    
    // ABA CLIENTES
    private VBox criarAbaClientes() {
        VBox aba = new VBox(10);
        aba.setPadding(new Insets(10));
        aba.setAlignment(Pos.TOP_CENTER);
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));
        criarFormularioCliente(layout);
        criarTabelaClientes(layout);
        criarBotoesCliente(layout);
        if (layout.getLeft() != null) {
            ((VBox) layout.getLeft()).setMaxWidth(350);
        }
        aba.getChildren().add(layout);
        return aba;
    }
    
    // ABA VENDAS
    private VBox criarAbaVendas() {
        VBox aba = new VBox(10);
        aba.setPadding(new Insets(10));
        aba.setAlignment(Pos.TOP_CENTER);
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));
        criarFormularioVenda(layout);
        criarTabelaVendas(layout);
        criarBotoesVenda(layout);
        if (layout.getLeft() != null) {
            ((VBox) layout.getLeft()).setMaxWidth(350);
        }
        aba.getChildren().add(layout);
        return aba;
    }
    
    // CLIENTES - FORMULÁRIO
    private void criarFormularioCliente(BorderPane layout) {
        VBox formulario = new VBox(15);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");

        Label tituloForm = new Label("Dados do Cliente");
        tituloForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        txtClienteId = new TextField();
        txtClienteId.setPromptText("ID (automático)");
        txtClienteId.setEditable(false);
        txtClienteId.setStyle("-fx-background-color: #e9ecef;");

        txtClienteNome = new TextField();
        txtClienteNome.setPromptText("Nome do cliente");

        txtClienteCpf = new TextField();
        txtClienteCpf.setPromptText("CPF");

        txtClienteTelefone = new TextField();
        txtClienteTelefone.setPromptText("Telefone");

        txtClienteEmail = new TextField();
        txtClienteEmail.setPromptText("E-mail");

        txtClienteEndereco = new TextField();
        txtClienteEndereco.setPromptText("Endereço");

        grid.add(new Label("ID:"), 0, 0);
        grid.add(txtClienteId, 1, 0);
        grid.add(new Label("Nome:"), 0, 1);
        grid.add(txtClienteNome, 1, 1);
        grid.add(new Label("CPF:"), 0, 2);
        grid.add(txtClienteCpf, 1, 2);
        grid.add(new Label("Telefone:"), 0, 3);
        grid.add(txtClienteTelefone, 1, 3);
        grid.add(new Label("E-mail:"), 0, 4);
        grid.add(txtClienteEmail, 1, 4);
        grid.add(new Label("Endereço:"), 0, 5);
        grid.add(txtClienteEndereco, 1, 5);

        formulario.getChildren().addAll(tituloForm, grid);
        layout.setLeft(formulario);
    }

    // CLIENTES - TABELA
    private void criarTabelaClientes(BorderPane layout) {
        VBox containerTabela = new VBox(10);
        containerTabela.setPadding(new Insets(20));

        Label tituloTabela = new Label("Clientes Cadastrados");
        tituloTabela.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        tabelaClientes = new TableView<>();
        tabelaClientes.setEditable(false);
        tabelaClientes.setPrefHeight(400);

        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Cliente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(180);

        TableColumn<Cliente, String> colCpf = new TableColumn<>("CPF");
        colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colCpf.setPrefWidth(120);

        TableColumn<Cliente, String> colTelefone = new TableColumn<>("Telefone");
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colTelefone.setPrefWidth(120);

        TableColumn<Cliente, String> colEmail = new TableColumn<>("E-mail");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);

        TableColumn<Cliente, String> colEndereco = new TableColumn<>("Endereço");
        colEndereco.setCellValueFactory(new PropertyValueFactory<>("endereco"));
        colEndereco.setPrefWidth(180);

        TableColumn<Cliente, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(80);

        tabelaClientes.getColumns().addAll(colId, colNome, colCpf, colTelefone, colEmail, colEndereco, colStatus);

        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                carregarClienteNoFormulario(newSelection);
            }
        });

        containerTabela.getChildren().addAll(tituloTabela, tabelaClientes);
        layout.setCenter(containerTabela);
    }

    // CLIENTES - BOTÕES
    private void criarBotoesCliente(BorderPane layout) {
        VBox botoes = new VBox(10);
        botoes.setPadding(new Insets(20));
        botoes.setAlignment(Pos.CENTER);
        botoes.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");

        Label tituloBotoes = new Label("Operações");
        tituloBotoes.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Button btnNovo = new Button("Novo Cliente");
        btnNovo.setPrefWidth(150);
        btnNovo.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        btnNovo.setOnAction(e -> novoCliente());

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setPrefWidth(150);
        btnSalvar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> salvarCliente());

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setPrefWidth(150);
        btnAtualizar.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black;");
        btnAtualizar.setOnAction(e -> atualizarCliente());

        Button btnExcluir = new Button("Excluir");
        btnExcluir.setPrefWidth(150);
        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnExcluir.setOnAction(e -> excluirCliente());

        Button btnBuscar = new Button("Buscar por ID");
        btnBuscar.setPrefWidth(150);
        btnBuscar.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white;");
        btnBuscar.setOnAction(e -> buscarCliente());

        Button btnLimpar = new Button("Limpar Formulário");
        btnLimpar.setPrefWidth(150);
        btnLimpar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
        btnLimpar.setOnAction(e -> limparFormularioCliente());

        botoes.getChildren().addAll(tituloBotoes, btnNovo, btnSalvar, btnAtualizar, btnExcluir, btnBuscar, btnLimpar);
        layout.setRight(botoes);
    }

    // CLIENTES - LÓGICA AUXILIAR
    private void carregarClientes() {
        try {
            List<Cliente> clientes = clienteService.listarTodosClientes();
            listaClientes = FXCollections.observableArrayList(clientes);
            tabelaClientes.setItems(listaClientes);
            log("Clientes carregados: " + clientes.size() + " registros");
        } catch (Exception e) {
            logger.error("Erro ao carregar clientes", e);
            mostrarErro("Erro ao carregar clientes", e.getMessage());
        }
    }

    private void carregarClienteNoFormulario(Cliente cliente) {
        txtClienteId.setText(String.valueOf(cliente.getId()));
        txtClienteNome.setText(cliente.getNome());
        txtClienteCpf.setText(cliente.getCpf());
        txtClienteTelefone.setText(cliente.getTelefone());
        txtClienteEmail.setText(cliente.getEmail());
        txtClienteEndereco.setText(cliente.getEndereco());
        log("Cliente selecionado: " + cliente.getNome());
    }

    private void novoCliente() {
        limparFormularioCliente();
        txtClienteId.setText("Novo");
        log("Preparando para inserir novo cliente");
    }

    private void salvarCliente() {
        try {
            if (!validarFormularioCliente()) return;
            Cliente cliente = criarClienteDoFormulario();
            boolean sucesso = clienteService.cadastrarCliente(cliente);
            if (sucesso) {
                log("Cliente inserido com sucesso: " + cliente.getNome());
                carregarClientes();
                limparFormularioCliente();
            } else {
                mostrarErro("Erro", "Falha ao inserir cliente. Verifique os dados.");
            }
        } catch (Exception e) {
            logger.error("Erro ao salvar cliente", e);
            mostrarErro("Erro ao salvar cliente", e.getMessage());
        }
    }

    private void atualizarCliente() {
        try {
            if (!validarFormularioCliente()) return;
            String idText = txtClienteId.getText();
            if (idText.equals("Novo") || idText.isEmpty()) {
                mostrarErro("Erro", "Selecione um cliente para atualizar");
                return;
            }
            int id = Integer.parseInt(idText);
            Cliente cliente = criarClienteDoFormulario();
            cliente.setId(id);
            boolean sucesso = clienteService.atualizarCliente(cliente);
            if (sucesso) {
                log("Cliente atualizado com sucesso: " + cliente.getNome());
                carregarClientes();
                limparFormularioCliente();
            } else {
                mostrarErro("Erro", "Falha ao atualizar cliente. Verifique os dados.");
            }
        } catch (Exception e) {
            logger.error("Erro ao atualizar cliente", e);
            mostrarErro("Erro ao atualizar cliente", e.getMessage());
        }
    }

    private void excluirCliente() {
        try {
            String idText = txtClienteId.getText();
            if (idText.equals("Novo") || idText.isEmpty()) {
                mostrarErro("Erro", "Selecione um cliente para excluir");
                return;
            }
            int id = Integer.parseInt(idText);
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Exclusão");
            alert.setHeaderText("Excluir Cliente");
            alert.setContentText("Tem certeza que deseja excluir o cliente ID " + id + "?");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean sucesso = clienteService.removerCliente(id);
                if (sucesso) {
                    log("Cliente excluído com sucesso: ID " + id);
                    carregarClientes();
                    limparFormularioCliente();
                } else {
                    if (clienteService.buscarClientePorId(id).isEmpty()) {
                        mostrarErro("Cliente já removido", "Este cliente já foi removido do banco de dados.");
                    } else {
                        mostrarErro("Erro", "Falha ao excluir cliente.");
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Erro ao excluir cliente", e);
            mostrarErro("Erro ao excluir cliente", e.getMessage());
        }
    }

    private void buscarCliente() {
        try {
            String idText = txtClienteId.getText();
            if (idText.isEmpty() || idText.equals("Novo")) {
                mostrarErro("Erro", "Digite um ID válido para buscar");
                return;
            }
            int id = Integer.parseInt(idText);
            Optional<Cliente> clienteOpt = clienteService.buscarClientePorId(id);
            if (clienteOpt.isPresent()) {
                Cliente cliente = clienteOpt.get();
                carregarClienteNoFormulario(cliente);
                log("Cliente encontrado: " + cliente.getNome());
            } else {
                log("Cliente não encontrado com ID: " + id);
                mostrarErro("Cliente não encontrado", "Nenhum cliente encontrado com ID " + id);
            }
        } catch (NumberFormatException e) {
            mostrarErro("Erro", "ID deve ser um número válido");
        } catch (Exception e) {
            logger.error("Erro ao buscar cliente", e);
            mostrarErro("Erro ao buscar cliente", e.getMessage());
        }
    }

    private void limparFormularioCliente() {
        txtClienteId.clear();
        txtClienteNome.clear();
        txtClienteCpf.clear();
        txtClienteTelefone.clear();
        txtClienteEmail.clear();
        txtClienteEndereco.clear();
        tabelaClientes.getSelectionModel().clearSelection();
        log("Formulário de cliente limpo");
    }

    private boolean validarFormularioCliente() {
        if (txtClienteNome.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Nome é obrigatório");
            return false;
        }
        if (txtClienteCpf.getText().trim().isEmpty()) {
            mostrarErro("Erro", "CPF é obrigatório");
            return false;
        }
        return true;
    }

    private Cliente criarClienteDoFormulario() {
        Cliente cliente = new Cliente();
        cliente.setNome(txtClienteNome.getText().trim());
        cliente.setCpf(txtClienteCpf.getText().trim());
        cliente.setTelefone(txtClienteTelefone.getText().trim());
        cliente.setEmail(txtClienteEmail.getText().trim());
        cliente.setEndereco(txtClienteEndereco.getText().trim());
        cliente.setStatus("ativo");
        return cliente;
    }
    
    // VENDAS - FORMULÁRIO
    private void criarFormularioVenda(BorderPane layout) {
        VBox formulario = new VBox(15);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");

        Label tituloForm = new Label("Registrar Venda");
        tituloForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        txtVendaId = new TextField();
        txtVendaId.setPromptText("ID (automático)");
        txtVendaId.setEditable(false);
        txtVendaId.setStyle("-fx-background-color: #e9ecef;");

        cbVendaCliente = new ComboBox<>();
        cbVendaCliente.setPromptText("Selecione o cliente");
        cbVendaCliente.setMinWidth(200);

        cbVendaProduto = new ComboBox<>();
        cbVendaProduto.setPromptText("Selecione o produto");
        cbVendaProduto.setMinWidth(200);

        txtVendaQuantidade = new TextField();
        txtVendaQuantidade.setPromptText("Quantidade");

        txtVendaValorTotal = new TextField();
        txtVendaValorTotal.setPromptText("Valor Total (R$)");
        txtVendaValorTotal.setEditable(false);
        txtVendaValorTotal.setStyle("-fx-background-color: #e9ecef;");

        grid.add(new Label("ID Venda:"), 0, 0);
        grid.add(txtVendaId, 1, 0);
        grid.add(new Label("Cliente:"), 0, 1);
        grid.add(cbVendaCliente, 1, 1);
        grid.add(new Label("Produto:"), 0, 2);
        grid.add(cbVendaProduto, 1, 2);
        grid.add(new Label("Quantidade:"), 0, 3);
        grid.add(txtVendaQuantidade, 1, 3);
        grid.add(new Label("Valor Total:"), 0, 4);
        grid.add(txtVendaValorTotal, 1, 4);

        // Atualizar valor total ao mudar produto ou quantidade
        cbVendaProduto.setOnAction(e -> atualizarValorTotalVenda());
        txtVendaQuantidade.textProperty().addListener((obs, oldVal, newVal) -> atualizarValorTotalVenda());

        formulario.getChildren().addAll(tituloForm, grid);
        layout.setLeft(formulario);
    }

    // VENDAS - TABELA
    private void criarTabelaVendas(BorderPane layout) {
        VBox containerTabela = new VBox(10);
        containerTabela.setPadding(new Insets(20));

        Label tituloTabela = new Label("Vendas Registradas");
        tituloTabela.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        tabelaVendas = new TableView<>();
        tabelaVendas.setEditable(false);
        tabelaVendas.setPrefHeight(400);

        TableColumn<Venda, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Venda, Integer> colClienteId = new TableColumn<>("Cliente ID");
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("clienteId"));
        colClienteId.setPrefWidth(80);

        TableColumn<Venda, Integer> colProdutoId = new TableColumn<>("Produto ID");
        colProdutoId.setCellValueFactory(new PropertyValueFactory<>("produtoId"));
        colProdutoId.setPrefWidth(80);

        TableColumn<Venda, Integer> colQuantidade = new TableColumn<>("Quantidade");
        colQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colQuantidade.setPrefWidth(80);

        TableColumn<Venda, java.math.BigDecimal> colValorTotal = new TableColumn<>("Valor Total");
        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
        colValorTotal.setPrefWidth(100);

        TableColumn<Venda, java.time.LocalDateTime> colDataVenda = new TableColumn<>("Data Venda");
        colDataVenda.setCellValueFactory(new PropertyValueFactory<>("dataVenda"));
        colDataVenda.setPrefWidth(160);

        tabelaVendas.getColumns().addAll(colId, colClienteId, colProdutoId, colQuantidade, colValorTotal, colDataVenda);

        tabelaVendas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                carregarVendaNoFormulario(newSelection);
            }
        });

        containerTabela.getChildren().addAll(tituloTabela, tabelaVendas);
        layout.setCenter(containerTabela);
    }

    // VENDAS - BOTÕES
    private void criarBotoesVenda(BorderPane layout) {
        VBox botoes = new VBox(10);
        botoes.setPadding(new Insets(20));
        botoes.setAlignment(Pos.CENTER);
        botoes.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");

        Label tituloBotoes = new Label("Operações");
        tituloBotoes.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Button btnNova = new Button("Nova Venda");
        btnNova.setPrefWidth(150);
        btnNova.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        btnNova.setOnAction(e -> novaVenda());

        Button btnRegistrar = new Button("Registrar Venda");
        btnRegistrar.setPrefWidth(150);
        btnRegistrar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        btnRegistrar.setOnAction(e -> registrarVenda());

        Button btnBuscar = new Button("Buscar por ID");
        btnBuscar.setPrefWidth(150);
        btnBuscar.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white;");
        btnBuscar.setOnAction(e -> buscarVenda());

        Button btnLimpar = new Button("Limpar Formulário");
        btnLimpar.setPrefWidth(150);
        btnLimpar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
        btnLimpar.setOnAction(e -> limparFormularioVenda());

        botoes.getChildren().addAll(tituloBotoes, btnNova, btnRegistrar, btnBuscar, btnLimpar);
        layout.setRight(botoes);
    }

    // VENDAS - LÓGICA AUXILIAR
    private void carregarVendas() {
        try {
            List<Venda> vendas = vendaService.listarTodasVendas();
            listaVendas = FXCollections.observableArrayList(vendas);
            tabelaVendas.setItems(listaVendas);
            log("Vendas carregadas: " + vendas.size() + " registros");
        } catch (Exception e) {
            logger.error("Erro ao carregar vendas", e);
            mostrarErro("Erro ao carregar vendas", e.getMessage());
        }
        // Carregar clientes e produtos nos ComboBox
        try {
            List<Cliente> clientes = clienteService.listarTodosClientes();
            cbVendaCliente.setItems(FXCollections.observableArrayList(clientes));
            List<Produto> produtos = produtoService.listarTodosProdutos();
            cbVendaProduto.setItems(FXCollections.observableArrayList(produtos));
        } catch (Exception e) {
            logger.error("Erro ao carregar clientes/produtos para venda", e);
        }
    }

    private void carregarVendaNoFormulario(Venda venda) {
        txtVendaId.setText(String.valueOf(venda.getId()));
        // Selecionar cliente e produto nos ComboBox
        cbVendaCliente.getSelectionModel().select(
            cbVendaCliente.getItems().stream().filter(c -> c.getId().equals(venda.getClienteId())).findFirst().orElse(null)
        );
        cbVendaProduto.getSelectionModel().select(
            cbVendaProduto.getItems().stream().filter(p -> p.getId().equals(venda.getProdutoId())).findFirst().orElse(null)
        );
        txtVendaQuantidade.setText(String.valueOf(venda.getQuantidade()));
        txtVendaValorTotal.setText(String.valueOf(venda.getValorTotal()));
        log("Venda selecionada: ID " + venda.getId());
    }

    private void novaVenda() {
        limparFormularioVenda();
        txtVendaId.setText("Nova");
        log("Preparando para registrar nova venda");
    }

    private void registrarVenda() {
        try {
            if (!validarFormularioVenda()) return;
            Venda venda = criarVendaDoFormulario();
            boolean sucesso = vendaService.registrarVenda(venda);
            if (sucesso) {
                log("Venda registrada com sucesso. ID: " + venda.getId());
                carregarVendas();
                limparFormularioVenda();
            } else {
                mostrarErro("Erro", "Falha ao registrar venda. Verifique os dados.");
            }
        } catch (Exception e) {
            logger.error("Erro ao registrar venda", e);
            mostrarErro("Erro ao registrar venda", e.getMessage());
        }
    }

    private void buscarVenda() {
        try {
            String idText = txtVendaId.getText();
            if (idText.isEmpty() || idText.equals("Nova")) {
                mostrarErro("Erro", "Digite um ID válido para buscar");
                return;
            }
            int id = Integer.parseInt(idText);
            Optional<Venda> vendaOpt = vendaService.buscarVendaPorId(id);
            if (vendaOpt.isPresent()) {
                Venda venda = vendaOpt.get();
                carregarVendaNoFormulario(venda);
                log("Venda encontrada: ID " + venda.getId());
            } else {
                log("Venda não encontrada com ID: " + id);
                mostrarErro("Venda não encontrada", "Nenhuma venda encontrada com ID " + id);
            }
        } catch (NumberFormatException e) {
            mostrarErro("Erro", "ID deve ser um número válido");
        } catch (Exception e) {
            logger.error("Erro ao buscar venda", e);
            mostrarErro("Erro ao buscar venda", e.getMessage());
        }
    }

    private void limparFormularioVenda() {
        txtVendaId.clear();
        cbVendaCliente.getSelectionModel().clearSelection();
        cbVendaProduto.getSelectionModel().clearSelection();
        txtVendaQuantidade.clear();
        txtVendaValorTotal.clear();
        tabelaVendas.getSelectionModel().clearSelection();
        log("Formulário de venda limpo");
    }

    private boolean validarFormularioVenda() {
        if (cbVendaCliente.getValue() == null) {
            mostrarErro("Erro", "Selecione um cliente");
            return false;
        }
        if (cbVendaProduto.getValue() == null) {
            mostrarErro("Erro", "Selecione um produto");
            return false;
        }
        if (txtVendaQuantidade.getText().trim().isEmpty()) {
            mostrarErro("Erro", "Quantidade é obrigatória");
            return false;
        }
        try {
            int qtd = Integer.parseInt(txtVendaQuantidade.getText());
            if (qtd <= 0) {
                mostrarErro("Erro", "Quantidade deve ser maior que zero");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarErro("Erro", "Quantidade deve ser um número válido");
            return false;
        }
        return true;
    }

    private Venda criarVendaDoFormulario() {
        Venda venda = new Venda();
        venda.setClienteId(cbVendaCliente.getValue().getId());
        venda.setProdutoId(cbVendaProduto.getValue().getId());
        venda.setQuantidade(Integer.parseInt(txtVendaQuantidade.getText()));
        // Valor total calculado
        java.math.BigDecimal preco = cbVendaProduto.getValue().getPreco();
        int qtd = Integer.parseInt(txtVendaQuantidade.getText());
        venda.setValorTotal(preco.multiply(new java.math.BigDecimal(qtd)));
        venda.setDataVenda(java.time.LocalDateTime.now());
        return venda;
    }

    private void atualizarValorTotalVenda() {
        Produto produto = cbVendaProduto.getValue();
        String qtdStr = txtVendaQuantidade.getText();
        if (produto != null && qtdStr != null && !qtdStr.isEmpty()) {
            try {
                int qtd = Integer.parseInt(qtdStr);
                if (qtd > 0) {
                    java.math.BigDecimal total = produto.getPreco().multiply(new java.math.BigDecimal(qtd));
                    txtVendaValorTotal.setText(total.toString());
                    return;
                }
            } catch (NumberFormatException ignored) {}
        }
        txtVendaValorTotal.clear();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
} 