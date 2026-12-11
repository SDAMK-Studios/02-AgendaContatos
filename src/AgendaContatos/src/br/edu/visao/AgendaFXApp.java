package br.edu.visao;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import br.edu.conexao.Conexao;
import br.edu.conexao.InicializadorBanco;
import br.edu.controle.AgendaController;
import br.edu.dao.ContatoDAO;
import br.edu.modelo.Contato;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AgendaFXApp extends Application {

    private static final String VERSAO = "V1.0";

    private AgendaController controller;
    private int usuarioId = 1;
    private String nomeUsuario = "Usuário";
    private boolean bancoConectado = false;

    private Stage primaryStage;
    private Image iconeApp;

    private final ObservableList<Contato> listaMaster = FXCollections.observableArrayList();
    private FilteredList<Contato> listaFiltrada;
    private TableView<Contato> tabelaContatos;

    private TextField txtPesquisa;
    private Button btnEditar;
    private Button btnExcluir;
    private Label lblStatusEsquerda;
    private Label lblSaudacao;
    private Label lblSubtitulo;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.iconeApp = carregarIconeSDAMK();

        lerUsuarioIdDosParametros();
        inicializarBackend();

        stage.setTitle("Agenda de Contatos - SDAMK Studios " + VERSAO);
        aplicarIcone(stage);

        StackPane rootStack = new StackPane();
        Canvas fundoCanvas = new Canvas(980, 680);
        desenharFundoTematico(fundoCanvas);

        VBox layoutPrincipal = new VBox(16);
        layoutPrincipal.setPadding(new Insets(24, 30, 18, 30));

        // 1. Cabecalho (Avatar + Saudacao "Olá, [Nome do Usuário]!" + Subtitulo)
        HBox cabecalho = criarCabecalho();

        // 2. Barra de acoes (Pesquisa em tempo real + Botoes do mockup)
        HBox barraAcoes = criarBarraAcoes();

        // 3. Card principal com a tabela de contatos
        VBox cardTabela = criarCardTabela();
        VBox.setVgrow(cardTabela, Priority.ALWAYS);

        // 4. Rodape com status do banco e dicas de atalhos
        HBox rodape = criarRodape();

        layoutPrincipal.getChildren().addAll(cabecalho, barraAcoes, cardTabela, rodape);
        rootStack.getChildren().addAll(fundoCanvas, layoutPrincipal);

        Scene scene = new Scene(rootStack, 980, 680);
        scene.getStylesheets().add(criarCssEmbutido());

        // Redimensionamento dinamico do fundo tematico
        fundoCanvas.widthProperty().bind(scene.widthProperty());
        fundoCanvas.heightProperty().bind(scene.heightProperty());
        fundoCanvas.widthProperty().addListener((obs, o, n) -> desenharFundoTematico(fundoCanvas));
        fundoCanvas.heightProperty().addListener((obs, o, n) -> desenharFundoTematico(fundoCanvas));

        // Atalho Ctrl+N para adicionar novo contato
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN),
                () -> abrirModalContato(null)
        );

        stage.setMinWidth(860);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();

        carregarContatosDoBanco();
    }

    // =========================================================================
    // INICIALIZACAO DE BANCO E USUARIO
    // =========================================================================

    private void lerUsuarioIdDosParametros() {
        List<String> params = getParameters().getRaw();
        if (params != null && !params.isEmpty()) {
            try {
                int idLido = Integer.parseInt(params.get(0).trim());
                if (idLido > 0) {
                    this.usuarioId = idLido;
                }
            } catch (NumberFormatException ignored) {
                this.usuarioId = 1;
            }
        }
    }

    private void inicializarBackend() {
        try {
            Conexao conexao = new Conexao();
            InicializadorBanco init = new InicializadorBanco(conexao);
            init.prepararBanco(true);
            init.prepararTabela(true);

            ContatoDAO dao = new ContatoDAO(conexao, usuarioId);
            this.controller = new AgendaController(dao);
            this.nomeUsuario = controller.obterNomeUsuario();
            this.bancoConectado = true;
        } catch (SQLException e) {
            this.bancoConectado = false;
            System.err.println("[AGENDA-FX] Erro ao inicializar banco: " + e.getMessage());
        }
    }

    private void carregarContatosDoBanco() {
        if (!bancoConectado || controller == null) {
            atualizarBarraStatus();
            return;
        }

        try {
            List<Contato> contatos = controller.listarContatos();
            listaMaster.setAll(contatos);
            atualizarEstadoBotoes();
            atualizarBarraStatus();
        } catch (SQLException e) {
            mostrarAlertaSimples("Erro ao carregar contatos",
                    "Não foi possível consultar o banco sdamk_db:\n" + e.getMessage(), true);
        }
    }

    // =========================================================================
    // COMPONENTES DA TELA PRINCIPAL
    // =========================================================================

    private HBox criarCabecalho() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(4, 4, 4, 4));

        StackPane avatar = criarAvatarTopo();

        VBox textos = new VBox(2);
        textos.setAlignment(Pos.CENTER_LEFT);

        HBox linhaTitulo = new HBox(8);
        linhaTitulo.setAlignment(Pos.CENTER_LEFT);

        lblSaudacao = new Label("Olá, " + nomeUsuario + "!");
        lblSaudacao.setStyle(
                "-fx-text-fill: #2e1065; " +
                "-fx-font-size: 32px; " +
                "-fx-font-weight: 900; " +
                "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.95), 4, 0.8, 0, 0);"
        );

        Label estrelaDourada = new Label("★");
        estrelaDourada.setStyle(
                "-fx-background-color: #facc15; " +
                "-fx-text-fill: #ffffff; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 999px; " +
                "-fx-padding: 2px 7px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(202, 138, 4, 0.35), 6, 0, 0, 2);"
        );

        linhaTitulo.getChildren().addAll(lblSaudacao, estrelaDourada);

        lblSubtitulo = new Label("Gerencie seus contatos com segurança • Usuário ID: " + usuarioId);
        lblSubtitulo.setStyle(
                "-fx-text-fill: #4c1d95; " +
                "-fx-font-size: 13.5px; " +
                "-fx-font-weight: bold;"
        );

        textos.getChildren().addAll(linhaTitulo, lblSubtitulo);
        header.getChildren().addAll(avatar, textos);
        return header;
    }

    private HBox criarBarraAcoes() {
        HBox barra = new HBox(10);
        barra.setAlignment(Pos.CENTER_LEFT);

        // Caixa de pesquisa com icone de lupa
        HBox caixaPesquisa = new HBox(8);
        caixaPesquisa.setAlignment(Pos.CENTER_LEFT);
        caixaPesquisa.setPadding(new Insets(0, 12, 0, 12));
        caixaPesquisa.setPrefHeight(40);
        caixaPesquisa.setMinWidth(230);
        caixaPesquisa.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-background-radius: 12px; " +
                "-fx-border-color: #c4b5fd; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 12px;"
        );

        txtPesquisa = new TextField();
        txtPesquisa.setPromptText("Pesquisar por nome, celular ou e-mail...");
        txtPesquisa.setStyle(
                "-fx-background-color: transparent; " +
                "-fx-text-fill: #1e1b4b; " +
                "-fx-font-size: 13.5px; " +
                "-fx-padding: 0;"
        );
        HBox.setHgrow(txtPesquisa, Priority.ALWAYS);

        Label iconeLupa = new Label("🔍");
        iconeLupa.setStyle("-fx-text-fill: #5b21b6; -fx-font-size: 14px;");

        caixaPesquisa.getChildren().addAll(txtPesquisa, iconeLupa);
        HBox.setHgrow(caixaPesquisa, Priority.ALWAYS);

        Button btnAdicionar = criarBotaoPrimario("+ Adicionar Contato");
        btnAdicionar.setOnAction(e -> abrirModalContato(null));

        btnEditar = criarBotaoSecundario("Editar");
        btnEditar.setDisable(true);
        btnEditar.setOnAction(e -> {
            Contato sel = tabelaContatos.getSelectionModel().getSelectedItem();
            if (sel != null) {
                abrirModalContato(sel);
            }
        });

        btnExcluir = criarBotaoPerigo("Excluir");
        btnExcluir.setDisable(true);
        btnExcluir.setOnAction(e -> {
            List<Contato> selecionados = new ArrayList<>(tabelaContatos.getSelectionModel().getSelectedItems());
            if (!selecionados.isEmpty()) {
                abrirModalConfirmarExclusao(selecionados);
            }
        });

        Button btnSobre = criarBotaoSecundario("Sobre o Sistema");
        btnSobre.setOnAction(e -> abrirModalSobre());

        Button btnSair = criarBotaoEscuro("Sair");
        btnSair.setOnAction(e -> primaryStage.close());

        barra.getChildren().addAll(caixaPesquisa, btnAdicionar, btnEditar, btnExcluir, btnSobre, btnSair);
        return barra;
    }

    @SuppressWarnings("deprecation")
    private VBox criarCardTabela() {
        VBox card = new VBox(0);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.94); " +
                "-fx-background-radius: 20px; " +
                "-fx-border-color: rgba(167, 139, 250, 0.65); " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 20px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(46, 16, 101, 0.14), 18, 0, 0, 6);"
        );

        tabelaContatos = new TableView<>();
        tabelaContatos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaContatos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Label lblVazio = new Label("Nenhum contato cadastrado.\nClique em \"+ Adicionar Contato\" para começar.");
        lblVazio.setStyle("-fx-text-fill: #6d28d9; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-alignment: center;");
        tabelaContatos.setPlaceholder(lblVazio);

        TableColumn<Contato, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNome() != null ? data.getValue().getNome() : ""));
        colNome.setMinWidth(180);

        TableColumn<Contato, String> colIdade = new TableColumn<>("Idade");
        colIdade.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIdadeFormatada()));
        colIdade.setMinWidth(70);
        colIdade.setMaxWidth(95);
        colIdade.setStyle("-fx-alignment: CENTER;");

        TableColumn<Contato, String> colCelular = new TableColumn<>("Celular");
        colCelular.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCelular() != null ? data.getValue().getCelular() : ""));
        colCelular.setMinWidth(145);

        TableColumn<Contato, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEmail() != null ? data.getValue().getEmail() : ""));
        colEmail.setMinWidth(210);

        tabelaContatos.getColumns().addAll(List.of(colNome, colIdade, colCelular, colEmail));

        // Filtro em tempo real pela barra de pesquisa
        listaFiltrada = new FilteredList<>(listaMaster, c -> true);
        txtPesquisa.textProperty().addListener((obs, oldVal, newVal) -> {
            String termo = (newVal == null) ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(contato -> {
                if (termo.isEmpty()) {
                    return true;
                }
                if (contato.getNome() != null && contato.getNome().toLowerCase().contains(termo)) {
                    return true;
                }
                if (contato.getCelular() != null && contato.getCelular().toLowerCase().contains(termo)) {
                    return true;
                }
                if (contato.getEmail() != null && contato.getEmail().toLowerCase().contains(termo)) {
                    return true;
                }
                return contato.getIdade() != null && String.valueOf(contato.getIdade()).contains(termo);
            });
            atualizarBarraStatus();
        });

        SortedList<Contato> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tabelaContatos.comparatorProperty());
        tabelaContatos.setItems(listaOrdenada);

        // Atualiza botoes e barra de status ao mudar selecao (Shift / Ctrl / clique simples)
        tabelaContatos.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<Contato>) change -> {
                    atualizarEstadoBotoes();
                    atualizarBarraStatus();
                }
        );

        // Duplo clique em uma linha abre a edicao do contato
        tabelaContatos.setRowFactory(tv -> {
            TableRow<Contato> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    abrirModalContato(row.getItem());
                }
            });
            return row;
        });

        // Tecla DELETE exclui todos os contatos selecionados
        tabelaContatos.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                List<Contato> selecionados = new ArrayList<>(tabelaContatos.getSelectionModel().getSelectedItems());
                if (!selecionados.isEmpty()) {
                    abrirModalConfirmarExclusao(selecionados);
                    event.consume();
                }
            }
        });

        VBox.setVgrow(tabelaContatos, Priority.ALWAYS);
        card.getChildren().add(tabelaContatos);
        return card;
    }

    private HBox criarRodape() {
        HBox rodape = new HBox(12);
        rodape.setAlignment(Pos.CENTER_LEFT);
        rodape.setPadding(new Insets(2, 6, 0, 6));

        lblStatusEsquerda = new Label("Carregando...");
        lblStatusEsquerda.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        Label lblDica = new Label("Shift / Ctrl: seleção múltipla  •  Delete: excluir  •  Duplo clique: editar");
        lblDica.setStyle("-fx-text-fill: #5b21b6; -fx-font-size: 12px;");

        rodape.getChildren().addAll(lblStatusEsquerda, espacador, lblDica);
        return rodape;
    }

    private void atualizarEstadoBotoes() {
        int qtdSel = tabelaContatos.getSelectionModel().getSelectedItems().size();
        btnEditar.setDisable(qtdSel != 1);
        btnExcluir.setDisable(qtdSel == 0);
        btnExcluir.setText(qtdSel > 1 ? "Excluir (" + qtdSel + ")" : "Excluir");
    }

    private void atualizarBarraStatus() {
        int total = listaMaster.size();
        int exibidos = (listaFiltrada != null) ? listaFiltrada.size() : total;
        int selecionados = (tabelaContatos != null)
                ? tabelaContatos.getSelectionModel().getSelectedItems().size()
                : 0;

        String textoTotal = (total == 1) ? "1 contato cadastrado" : total + " contatos cadastrados";
        if (exibidos != total) {
            textoTotal += " (mostrando " + exibidos + ")";
        }

        String statusDb = bancoConectado ? "Banco sdamk_db conectado" : "Sem conexão com o MySQL";
        String textoSel = selecionados > 0
                ? "  |  " + selecionados + (selecionados == 1 ? " selecionado" : " selecionados")
                : "";

        lblStatusEsquerda.setText(textoTotal + "  |  " + statusDb + textoSel);
    }

    // =========================================================================
    // MODAL 1 e 2: ADICIONAR NOVO CONTATO / EDITAR CONTATO
    // =========================================================================

    private void abrirModalContato(Contato contatoExistente) {
        boolean modoEdicao = (contatoExistente != null);

        Stage modal = new Stage();
        modal.initOwner(primaryStage);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setResizable(false);
        modal.setTitle(modoEdicao ? "Editar Contato" : "Adicionar Contato");
        aplicarIcone(modal);

        VBox root = new VBox(14);
        root.setPadding(new Insets(22, 26, 22, 26));
        root.setPrefWidth(470);
        root.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-border-color: #facc15; " +
                "-fx-border-width: 3px 0 0 0;"
        );

        Label lblTitulo = new Label(modoEdicao ? "Editar Contato" : "Adicionar Novo Contato");
        lblTitulo.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 20px; -fx-font-weight: 900;");

        // Campo Nome (obrigatorio)
        TextField txtNome = criarCampoFormulario("Nome completo");
        VBox grupoNome = criarCampoComRotulo("Nome *", txtNome);

        // Linha 2: Idade + Celular
        TextField txtIdade = criarCampoFormulario("Ex: 20");
        txtIdade.setPrefWidth(110);
        txtIdade.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,3}") ? change : null));
        VBox grupoIdade = criarCampoComRotulo("Idade", txtIdade);

        TextField txtCelular = criarCampoFormulario("(85) 9XXXX-XXXX");
        aplicarMascaraCelular(txtCelular);
        VBox grupoCelular = criarCampoComRotulo("Celular", txtCelular);
        HBox.setHgrow(grupoCelular, Priority.ALWAYS);

        HBox linhaIdadeCelular = new HBox(14, grupoIdade, grupoCelular);

        // Campo Email
        TextField txtEmail = criarCampoFormulario("email@exemplo.com");
        VBox grupoEmail = criarCampoComRotulo("Email", txtEmail);

        // Preenche dados se for edicao
        if (modoEdicao) {
            txtNome.setText(contatoExistente.getNome() != null ? contatoExistente.getNome() : "");
            if (contatoExistente.getIdade() != null) {
                txtIdade.setText(String.valueOf(contatoExistente.getIdade()));
            }
            txtCelular.setText(contatoExistente.getCelular() != null ? contatoExistente.getCelular() : "");
            txtEmail.setText(contatoExistente.getEmail() != null ? contatoExistente.getEmail() : "");
        }

        Label lblErro = new Label();
        lblErro.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        lblErro.setVisible(false);
        lblErro.setManaged(false);

        Button btnSalvar = criarBotaoPrimario(modoEdicao ? "Atualizar" : "Salvar Contato");
        btnSalvar.setDefaultButton(true);

        Button btnCancelar = criarBotaoNeutro("Cancelar");
        btnCancelar.setCancelButton(true);
        btnCancelar.setOnAction(e -> modal.close());

        btnSalvar.setOnAction(e -> {
            String nome = txtNome.getText().trim();
            String idadeTexto = txtIdade.getText().trim();
            String celular = txtCelular.getText().trim();
            String email = txtEmail.getText().trim();

            if (nome.isEmpty()) {
                exibirErroModal(lblErro, "O campo Nome é obrigatório.");
                txtNome.requestFocus();
                return;
            }

            Integer idade = null;
            if (!idadeTexto.isEmpty()) {
                try {
                    int valor = Integer.parseInt(idadeTexto);
                    if (valor < 0 || valor > 150) {
                        exibirErroModal(lblErro, "Informe uma idade válida (entre 0 e 150).");
                        txtIdade.requestFocus();
                        return;
                    }
                    idade = valor;
                } catch (NumberFormatException ex) {
                    exibirErroModal(lblErro, "A idade deve conter apenas números.");
                    txtIdade.requestFocus();
                    return;
                }
            }

            if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
                exibirErroModal(lblErro, "Informe um e-mail válido ou deixe o campo em branco.");
                txtEmail.requestFocus();
                return;
            }

            try {
                if (modoEdicao) {
                    contatoExistente.setNome(nome);
                    contatoExistente.setIdade(idade);
                    contatoExistente.setCelular(celular);
                    contatoExistente.setEmail(email);
                    controller.atualizarContato(contatoExistente);
                } else {
                    controller.adicionarContato(nome, idade, celular, email);
                }
                carregarContatosDoBanco();
                modal.close();
            } catch (SQLException ex) {
                exibirErroModal(lblErro, "Erro ao salvar no banco: " + ex.getMessage());
            }
        });

        HBox botoes = new HBox(10, btnSalvar, btnCancelar);
        botoes.setAlignment(Pos.CENTER_RIGHT);
        botoes.setPadding(new Insets(6, 0, 0, 0));

        root.getChildren().addAll(lblTitulo, grupoNome, linhaIdadeCelular, grupoEmail, lblErro, botoes);

        Scene scene = new Scene(root);
        modal.setScene(scene);
        Platform.runLater(txtNome::requestFocus);
        modal.showAndWait();
    }

    // =========================================================================
    // MODAL 3: CONFIRMAR EXCLUSAO (1 OU VARIOS CONTATOS)
    // =========================================================================

    private void abrirModalConfirmarExclusao(List<Contato> selecionados) {
        Stage modal = new Stage();
        modal.initOwner(primaryStage);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setResizable(false);
        modal.setTitle("Confirmar Exclusão");
        aplicarIcone(modal);

        VBox root = new VBox(14);
        root.setPadding(new Insets(22, 26, 22, 26));
        root.setPrefWidth(430);
        root.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-border-color: #be123c; " +
                "-fx-border-width: 3px 0 0 0;"
        );

        Label lblTitulo = new Label("Confirmar Exclusão");
        lblTitulo.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 19px; -fx-font-weight: 900;");

        String mensagem;
        if (selecionados.size() == 1) {
            mensagem = "Tem certeza que deseja excluir o contato \"" + selecionados.get(0).getNome() + "\"?\n"
                    + "Esta ação não pode ser desfeita.";
        } else {
            String nomesResumo = selecionados.stream()
                    .limit(3)
                    .map(Contato::getNome)
                    .collect(Collectors.joining(", "));
            if (selecionados.size() > 3) {
                nomesResumo += " e mais " + (selecionados.size() - 3);
            }
            mensagem = "Tem certeza que deseja excluir os " + selecionados.size() + " contatos selecionados?\n("
                    + nomesResumo + ")\nEsta ação não pode ser desfeita.";
        }

        Label lblMensagem = new Label(mensagem);
        lblMensagem.setWrapText(true);
        lblMensagem.setStyle("-fx-text-fill: #334155; -fx-font-size: 13.5px;");

        Button btnConfirmar = criarBotaoPerigo(selecionados.size() > 1 ? "Excluir Todos" : "Excluir");
        btnConfirmar.setDefaultButton(true);
        btnConfirmar.setOnAction(e -> {
            try {
                List<Integer> ids = selecionados.stream()
                        .map(Contato::getId)
                        .collect(Collectors.toList());
                controller.excluirContatos(ids);
                carregarContatosDoBanco();
                modal.close();
            } catch (SQLException ex) {
                modal.close();
                mostrarAlertaSimples("Erro ao excluir",
                        "Não foi possível excluir os contatos:\n" + ex.getMessage(), true);
            }
        });

        Button btnCancelar = criarBotaoNeutro("Cancelar");
        btnCancelar.setCancelButton(true);
        btnCancelar.setOnAction(e -> modal.close());

        HBox botoes = new HBox(10, btnConfirmar, btnCancelar);
        botoes.setAlignment(Pos.CENTER_RIGHT);
        botoes.setPadding(new Insets(6, 0, 0, 0));

        root.getChildren().addAll(lblTitulo, lblMensagem, botoes);

        modal.setScene(new Scene(root));
        modal.showAndWait();
    }

    // =========================================================================
    // MODAL 4: SOBRE O SISTEMA
    // =========================================================================

    private void abrirModalSobre() {
        Stage modal = new Stage();
        modal.initOwner(primaryStage);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setResizable(false);
        modal.setTitle("Sobre o Sistema");
        aplicarIcone(modal);

        HBox corpo = new HBox(18);
        corpo.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(6);
        Label lblTitulo = new Label("Sobre o Sistema - Agenda " + VERSAO);
        lblTitulo.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 18px; -fx-font-weight: 900;");

        Label lblDesc = new Label(
                "Desenvolvido por SDAMK Studios.\n" +
                "Banco de dados unificado: sdamk_db (MySQL 8).\n" +
                "Privacidade total por conta (usuario_id).\n" +
                "Integrado com Sistema de Login e PokéIF."
        );
        lblDesc.setStyle("-fx-text-fill: #334155; -fx-font-size: 13px; -fx-line-spacing: 3px;");

        info.getChildren().addAll(lblTitulo, lblDesc);
        HBox.setHgrow(info, Priority.ALWAYS);

        StackPane emblema = criarEmblemaPokebola(52);
        corpo.getChildren().addAll(info, emblema);

        Button btnFechar = criarBotaoPrimario("Fechar");
        btnFechar.setDefaultButton(true);
        btnFechar.setCancelButton(true);
        btnFechar.setOnAction(e -> modal.close());

        HBox rodape = new HBox(btnFechar);
        rodape.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, corpo, rodape);
        root.setPadding(new Insets(22, 26, 20, 26));
        root.setPrefWidth(450);
        root.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-border-color: #5b21b6; " +
                "-fx-border-width: 3px 0 0 0;"
        );

        modal.setScene(new Scene(root));
        modal.showAndWait();
    }

    private void mostrarAlertaSimples(String titulo, String msg, boolean erro) {
        Stage modal = new Stage();
        modal.initOwner(primaryStage);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setResizable(false);
        modal.setTitle(titulo);
        aplicarIcone(modal);

        VBox root = new VBox(14);
        root.setPadding(new Insets(20, 24, 20, 24));
        root.setPrefWidth(400);
        root.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-border-color: " + (erro ? "#dc2626" : "#5b21b6") + "; " +
                "-fx-border-width: 3px 0 0 0;"
        );

        Label lblT = new Label(titulo);
        lblT.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 17px; -fx-font-weight: 900;");

        Label lblM = new Label(msg);
        lblM.setWrapText(true);
        lblM.setStyle("-fx-text-fill: #334155; -fx-font-size: 13px;");

        Button btnOk = criarBotaoPrimario("OK");
        btnOk.setDefaultButton(true);
        btnOk.setOnAction(e -> modal.close());

        HBox boxBtn = new HBox(btnOk);
        boxBtn.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(lblT, lblM, boxBtn);
        modal.setScene(new Scene(root));
        modal.showAndWait();
    }

    // =========================================================================
    // UTILITARIOS DE FORMULARIO, MASCARA E ICONE SDAMK
    // =========================================================================

    private void aplicarMascaraCelular(TextField campo) {
        final boolean[] atualizando = {false};

        campo.textProperty().addListener((obs, oldVal, newVal) -> {
            if (atualizando[0] || newVal == null) {
                return;
            }

            String digitos = newVal.replaceAll("\\D", "");
            if (digitos.length() > 11) {
                digitos = digitos.substring(0, 11);
            }

            String formatado;
            int len = digitos.length();
            if (len == 0) {
                formatado = "";
            } else if (len <= 2) {
                formatado = "(" + digitos;
            } else if (len <= 6) {
                formatado = "(" + digitos.substring(0, 2) + ") " + digitos.substring(2);
            } else if (len <= 10) {
                formatado = "(" + digitos.substring(0, 2) + ") "
                        + digitos.substring(2, 6) + "-" + digitos.substring(6);
            } else {
                formatado = "(" + digitos.substring(0, 2) + ") "
                        + digitos.substring(2, 7) + "-" + digitos.substring(7);
            }

            if (!formatado.equals(newVal)) {
                atualizando[0] = true;
                campo.setText(formatado);
                Platform.runLater(() -> campo.positionCaret(campo.getText().length()));
                atualizando[0] = false;
            }
        });
    }

    private Image carregarIconeSDAMK() {
        String[] caminhosPossiveis = {
                "../../resources/icons/iconeSDAMK.jpg",
                "../../resources/icons/iconeSDAMK.png",
                "resources/icons/iconeSDAMK.jpg",
                "resources/icons/iconeSDAMK.png",
                "../resources/icons/iconeSDAMK.jpg",
                "../resources/icons/iconeSDAMK.png"
        };

        File dirAtual = new File(System.getProperty("user.dir"));
        for (String caminho : caminhosPossiveis) {
            File arquivo = new File(dirAtual, caminho);
            if (arquivo.exists() && arquivo.isFile()) {
                return new Image(arquivo.toURI().toString());
            }
        }
        return null;
    }

    private void aplicarIcone(Stage stage) {
        if (iconeApp != null && !iconeApp.isError()) {
            stage.getIcons().setAll(iconeApp);
        }
    }

    private void exibirErroModal(Label lblErro, String msg) {
        lblErro.setText(msg);
        lblErro.setVisible(true);
        lblErro.setManaged(true);
    }

    private TextField criarCampoFormulario(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefHeight(38);
        tf.setStyle(
                "-fx-background-color: #faf5ff; " +
                "-fx-text-fill: #1e1b4b; " +
                "-fx-font-size: 13.5px; " +
                "-fx-background-radius: 10px; " +
                "-fx-border-color: #c4b5fd; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 10px; " +
                "-fx-padding: 0 12 0 12;"
        );
        return tf;
    }

    private VBox criarCampoComRotulo(String rotulo, TextField campo) {
        Label lbl = new Label(rotulo);
        lbl.setStyle("-fx-text-fill: #2e1065; -fx-font-size: 13px; -fx-font-weight: bold;");
        return new VBox(5, lbl, campo);
    }

    // =========================================================================
    // ESTILO DOS BOTOES (IDENTIDADE VISUAL DO LOGIN)
    // =========================================================================

    private Button criarBotaoPrimario(String texto) {
        Button btn = new Button(texto);
        String normal =
                "-fx-background-color: linear-gradient(to right, #5b21b6, #6d28d9, #5b21b6); " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #facc15; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 16px; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: linear-gradient(to right, #4c1d95, #5b21b6, #4c1d95); " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #eab308; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 16px; " +
                "-fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private Button criarBotaoSecundario(String texto) {
        Button btn = new Button(texto);
        String normal =
                "-fx-background-color: #ede9fe; " +
                "-fx-text-fill: #4c1d95; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #c4b5fd; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 14px; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #ddd6fe; " +
                "-fx-text-fill: #2e1065; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #7c3aed; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 14px; " +
                "-fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private Button criarBotaoPerigo(String texto) {
        Button btn = new Button(texto);
        String normal =
                "-fx-background-color: #9f1239; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #881337; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 15px; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #be123c; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #f43f5e; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 15px; " +
                "-fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private Button criarBotaoEscuro(String texto) {
        Button btn = new Button(texto);
        String normal =
                "-fx-background-color: #4c1d95; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-padding: 9px 15px; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #2e1065; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-padding: 9px 15px; " +
                "-fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private Button criarBotaoNeutro(String texto) {
        Button btn = new Button(texto);
        String normal =
                "-fx-background-color: #f1f5f9; " +
                "-fx-text-fill: #334155; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-width: 1.2px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 16px; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #e2e8f0; " +
                "-fx-text-fill: #0f172a; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 11px; " +
                "-fx-border-color: #94a3b8; " +
                "-fx-border-width: 1.2px; " +
                "-fx-border-radius: 11px; " +
                "-fx-padding: 9px 16px; " +
                "-fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    // =========================================================================
    // COMPONENTES GRAFICOS (MESMA PALETA DO LOGIN E MENU)
    // =========================================================================

    private StackPane criarAvatarTopo() {
        StackPane badge = new StackPane();
        Circle externo = new Circle(29);
        externo.setFill(Color.web("#5b21b6"));
        externo.setStroke(Color.web("#c4b5fd"));
        externo.setStrokeWidth(3);
        externo.setEffect(new DropShadow(10, Color.rgb(76, 29, 149, 0.30)));

        SVGPath icone = new SVGPath();
        icone.setContent(
                "M12 12c2.7 0 4.8-2.1 4.8-4.8S14.7 2.4 12 2.4 7.2 4.5 7.2 7.2 9.3 12 12 12zm0 2.4c-3.2 0-9.6 1.6-9.6 4.8v2.4h19.2v-2.4c0-3.2-6.4-4.8-9.6-4.8z"
        );
        double escala = 22.0 / 24.0;
        icone.setScaleX(escala);
        icone.setScaleY(escala);
        icone.setFill(Color.WHITE);

        badge.getChildren().addAll(externo, icone);
        return badge;
    }

    private StackPane criarEmblemaPokebola(double tamanho) {
        StackPane emblem = new StackPane();
        emblem.setPrefSize(tamanho, tamanho);
        emblem.setMaxSize(tamanho, tamanho);

        double r = tamanho / 2.0 - 2;
        Circle bg = new Circle(r, Color.web("#f5f0ff"));
        bg.setStroke(Color.web("#4c1d95"));
        bg.setStrokeWidth(2.5);

        SVGPath topo = new SVGPath();
        topo.setContent("M16 3 A13 13 0 0 1 29 16 L19 16 A3 3 0 0 0 13 16 L3 16 A13 13 0 0 1 16 3 Z");
        topo.setFill(Color.web("#5b21b6"));
        double esc = tamanho / 34.0;
        topo.setScaleX(esc);
        topo.setScaleY(esc);
        topo.setTranslateY(-r * 0.28);

        Circle centro = new Circle(r * 0.26, Color.web("#4c1d95"));
        Circle miolo = new Circle(r * 0.12, Color.WHITE);

        emblem.getChildren().addAll(bg, topo, centro, miolo);
        return emblem;
    }

    private void desenharFundoTematico(Canvas canvas) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();
        LinearGradient baseGrad = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f7f4ff")),
                new Stop(0.5, Color.web("#efe6ff")),
                new Stop(1, Color.web("#e3d2ff"))
        );
        gc.setFill(baseGrad);
        gc.fillRect(0, 0, w, h);

        desenharMarcaPokebola(gc, w * 0.92, h * 0.22, 120, Color.rgb(109, 40, 217, 0.14));
        desenharMarcaPokebola(gc, w * 0.05, h * 0.78, 95, Color.rgb(139, 92, 246, 0.14));
        desenharMarcaPokebola(gc, w * 0.88, h * 0.84, 52, Color.rgb(139, 92, 246, 0.12));

        // Detalhes geometricos sutis nos cantos (amarelo ouro e roxo royal)
        gc.setFill(Color.web("#facc15"));
        gc.fillPolygon(
                new double[]{0, w * 0.14, w * 0.02, 0},
                new double[]{0, 0, h * 0.18, h * 0.24},
                4
        );
        gc.setFill(Color.web("#4c1d95"));
        gc.fillPolygon(
                new double[]{w * 0.07, w * 0.18, w * 0.05, 0, 0},
                new double[]{0, 0, h * 0.11, h * 0.18, h * 0.08},
                5
        );

        gc.setFill(Color.web("#4c1d95"));
        gc.fillPolygon(
                new double[]{w * 0.84, w, w, w * 0.72},
                new double[]{h, h * 0.80, h, h},
                4
        );
        gc.setFill(Color.web("#facc15"));
        gc.fillPolygon(
                new double[]{w * 0.90, w, w, w * 0.80},
                new double[]{h, h * 0.88, h * 0.93, h},
                4
        );
    }

    private void desenharMarcaPokebola(GraphicsContext gc, double cx, double cy, double r, Color cor) {
        gc.save();
        gc.setStroke(cor);
        gc.setLineWidth(Math.max(2, r * 0.10));
        gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
        gc.strokeLine(cx - r, cy, cx - r * 0.32, cy);
        gc.strokeLine(cx + r * 0.32, cy, cx + r, cy);
        gc.strokeOval(cx - r * 0.32, cy - r * 0.32, r * 0.64, r * 0.64);
        gc.restore();
    }

    private String criarCssEmbutido() {
        String css = """
                .table-view {
                    -fx-background-color: transparent;
                    -fx-border-color: transparent;
                    -fx-table-cell-border-color: #f3e8ff;
                }
                .table-view .column-header-background {
                    -fx-background-color: #f5f0ff;
                    -fx-background-radius: 10px 10px 0 0;
                    -fx-border-color: #e9d5ff;
                    -fx-border-width: 0 0 1.5px 0;
                }
                .table-view .column-header, .table-view .filler {
                    -fx-background-color: transparent;
                    -fx-size: 40px;
                }
                .table-view .column-header .label {
                    -fx-text-fill: #2e1065;
                    -fx-font-weight: bold;
                    -fx-font-size: 13.5px;
                    -fx-alignment: CENTER_LEFT;
                    -fx-padding: 0 0 0 8px;
                }
                .table-row-cell {
                    -fx-background-color: #ffffff;
                    -fx-cell-size: 42px;
                    -fx-font-size: 13.5px;
                    -fx-text-fill: #1e1b4b;
                }
                .table-row-cell:odd {
                    -fx-background-color: #fcfaff;
                }
                .table-row-cell:hover {
                    -fx-background-color: #f5f0ff;
                }
                .table-row-cell:selected {
                    -fx-background-color: #ddd6fe;
                    -fx-text-fill: #2e1065;
                }
                .table-row-cell:selected .text {
                    -fx-fill: #2e1065;
                    -fx-font-weight: bold;
                }
                .table-cell {
                    -fx-padding: 0 8px 0 8px;
                    -fx-alignment: CENTER_LEFT;
                }
                """;
        String base64 = Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
        return "data:text/css;base64," + base64;
    }
}