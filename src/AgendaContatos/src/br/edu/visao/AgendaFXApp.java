package br.edu.visao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.conexao.Conexao;
import br.edu.conexao.InicializadorBanco;
import br.edu.controle.AgendaController;
import br.edu.dao.ContatoDAO;
import br.edu.dao.PerfilDAO;
import br.edu.modelo.Contato;
import br.edu.modelo.PerfilUsuario;
import br.edu.util.SomUtil;
import br.edu.util.TemaUtil;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Interface JavaFX V2 da 02-AgendaContatos (SDAMK Studios).
 * - 5 Temas CSS sincronizados (SDAMK, Claro, Escuro, Luna, Magma)
 * - Efeitos sonoros MP3 via SomUtil (AudioClip)
 * - Avatar circular 256x256px + Nome de Exibicao sincronizados com o Menu/Login
 * - CRUD completo, busca instantanea, mascara de celular e exclusao multipla (Shift/Ctrl + Delete)
 */
public class AgendaFXApp extends Application {

    private int usuarioId = 1;
    private AgendaController controller;
    private PerfilDAO perfilDAO;
    private PerfilUsuario perfilAtual;

    private final ObservableList<Contato> masterData = FXCollections.observableArrayList();
    private FilteredList<Contato> filteredData;

    private Stage primaryStage;
    private TableView<Contato> tabela;
    private TextField txtPesquisa;
    private Label lblSaudacao;
    private Label lblSubtituloUsuario;
    private Label lblBadgeStatus;
    private Label lblContador;
    private StackPane avatarContainer;
    private Button btnEditar;
    private Button btnExcluir;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.usuarioId = lerUsuarioIdDosParametros();

        SomUtil.preCarregar();

        try {
            Conexao conexao = new Conexao();
            InicializadorBanco init = new InicializadorBanco(conexao);
            if (!Conexao.isUsandoNuvem()) {
                init.prepararBanco(true);
            }
            init.prepararTabela(true);

            ContatoDAO contatoDAO = new ContatoDAO(conexao, usuarioId);
            this.controller = new AgendaController(contatoDAO);
            this.perfilDAO = new PerfilDAO();

            TemaUtil.carregarPreferenciasDoBanco(usuarioId);
            this.perfilAtual = perfilDAO.buscarPorId(usuarioId);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro de Conexão",
                    "Não foi possível conectar ao banco sdamk_db:\n" + e.getMessage());
            return;
        }

        BorderPane root = new BorderPane();
        root.getStyleClass().add("agenda-root");
        root.setTop(criarCabecalho());
        root.setCenter(criarConteudoPrincipal());
        root.setBottom(criarRodape());

        Scene scene = new Scene(root, 980, 650);
        TemaUtil.aplicarTema(scene);
        TemaUtil.aplicarIcone(stage);

        stage.setTitle("SDAMK Studios — Agenda de Contatos V2");
        stage.setMinWidth(820);
        stage.setMinHeight(540);
        stage.setScene(scene);

        // Sincronizacao automatica caso tema/som/perfil mudem no Menu enquanto a Agenda esta aberta
        stage.focusedProperty().addListener((obs, estavaFocado, estaFocado) -> {
            if (estaFocado) {
                TemaUtil.recarregarDoPreferences();
                recarregarPerfilDoBanco();
            }
        });

        carregarContatos();
        atualizarEstadoBotoes();
        stage.show();
    }

    private int lerUsuarioIdDosParametros() {
        List<String> raw = getParameters().getRaw();
        if (raw != null && !raw.isEmpty()) {
            try {
                int id = Integer.parseInt(raw.get(0).trim());
                if (id > 0) return id;
            } catch (NumberFormatException ignored) {
            }
        }
        return 1;
    }

    private HBox criarCabecalho() {
        avatarContainer = ModalConfiguracoesAgenda.criarAvatarCircular(
                perfilAtual, perfilAtual != null ? perfilAtual.getFotoPerfil() : null, 46);
        avatarContainer.setStyle("-fx-cursor: hand;");
        avatarContainer.setOnMouseClicked(e -> {
            SomUtil.tocarClique();
            abrirConfiguracoes();
        });

        lblSaudacao = new Label();
        lblSaudacao.getStyleClass().add("title-section");

        lblSubtituloUsuario = new Label();
        lblSubtituloUsuario.getStyleClass().add("label-muted");

        VBox boxUsuario = new VBox(2, lblSaudacao, lblSubtituloUsuario);
        boxUsuario.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblBadgeStatus = new Label();
        lblBadgeStatus.getStyleClass().add("badge-status");

        Button btnConfig = new Button("⚙ Configurações");
        btnConfig.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnConfig);
        btnConfig.setOnAction(e -> abrirConfiguracoes());

        Button btnSobre = new Button("ℹ Sobre");
        btnSobre.getStyleClass().add("btn-ghost");
        SomUtil.anexarSomBotao(btnSobre);
        btnSobre.setOnAction(e -> mostrarSobre());

        atualizarCabecalhoUsuario();

        HBox header = new HBox(14, avatarContainer, boxUsuario, spacer, lblBadgeStatus, btnConfig, btnSobre);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");
        return header;
    }

    private VBox criarConteudoPrincipal() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(18, 22, 12, 22));

        // --- Barra de Pesquisa e Acoes ---
        txtPesquisa = new TextField();
        txtPesquisa.setPromptText("🔍 Pesquisar por nome, celular, e-mail ou ID...");
        txtPesquisa.setPrefWidth(340);
        HBox.setHgrow(txtPesquisa, Priority.ALWAYS);
        SomUtil.anexarSomDigitacao(txtPesquisa);

        Button btnLimparBusca = new Button("✕");
        btnLimparBusca.getStyleClass().add("btn-icon");
        SomUtil.anexarSomBotao(btnLimparBusca);
        btnLimparBusca.setOnAction(e -> txtPesquisa.clear());

        Button btnNovo = new Button("＋ Novo Contato");
        btnNovo.getStyleClass().add("btn-primary");
        SomUtil.anexarSomBotao(btnNovo);
        btnNovo.setOnAction(e -> abrirModalContato(null));

        btnEditar = new Button("✎ Editar");
        btnEditar.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnEditar);
        btnEditar.setOnAction(e -> {
            Contato selecionado = tabela.getSelectionModel().getSelectedItem();
            if (selecionado != null) {
                abrirModalContato(selecionado);
            }
        });

        btnExcluir = new Button("🗑 Excluir");
        btnExcluir.getStyleClass().add("btn-danger");
        SomUtil.anexarSomBotao(btnExcluir);
        btnExcluir.setOnAction(e -> excluirSelecionados());

        Button btnAtualizar = new Button("↻");
        btnAtualizar.getStyleClass().add("btn-icon");
        SomUtil.anexarSomBotao(btnAtualizar);
        btnAtualizar.setOnAction(e -> carregarContatos());

        HBox toolbar = new HBox(10, txtPesquisa, btnLimparBusca, btnNovo, btnEditar, btnExcluir, btnAtualizar);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // --- Tabela de Contatos ---
        tabela = criarTabelaContatos();
        VBox.setVgrow(tabela, Priority.ALWAYS);

        filteredData = new FilteredList<>(masterData, p -> true);
        txtPesquisa.textProperty().addListener((obs, oldV, filtro) -> {
            String termo = filtro == null ? "" : filtro.trim().toLowerCase();
            filteredData.setPredicate(c -> {
                if (termo.isEmpty()) return true;
                return String.valueOf(c.getId()).contains(termo)
                        || contem(c.getNome(), termo)
                        || contem(c.getCelular(), termo)
                        || contem(c.getEmail(), termo)
                        || (c.getIdade() != null && String.valueOf(c.getIdade()).contains(termo));
            });
            atualizarContador();
        });

        SortedList<Contato> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(sortedData);

        container.getChildren().addAll(toolbar, tabela);
        return container;
    }

    private TableView<Contato> criarTabelaContatos() {
        TableView<Contato> tv = new TableView<>();
        tv.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("Nenhum contato encontrado. Clique em '＋ Novo Contato' para começar."));

        TableColumn<Contato, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Contato, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(c -> new SimpleStringProperty(nuloParaVazio(c.getValue().getNome())));
        colNome.setMinWidth(200);

        TableColumn<Contato, String> colIdade = new TableColumn<>("Idade");
        colIdade.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getIdade() != null ? c.getValue().getIdade() + " anos" : "—"));
        colIdade.setMinWidth(85);
        colIdade.setMaxWidth(110);

        TableColumn<Contato, String> colCel = new TableColumn<>("Celular");
        colCel.setCellValueFactory(c -> new SimpleStringProperty(nuloParaVazio(c.getValue().getCelular())));
        colCel.setMinWidth(155);

        TableColumn<Contato, String> colEmail = new TableColumn<>("E-mail");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(nuloParaVazio(c.getValue().getEmail())));
        colEmail.setMinWidth(210);

        tv.getColumns().addAll(colId, colNome, colIdade, colCel, colEmail);

        tv.getSelectionModel().getSelectedItems().addListener(
                (javafx.collections.ListChangeListener<Contato>) change -> atualizarEstadoBotoes());

        // Duplo clique abre edicao
        tv.setRowFactory(tableView -> {
            TableRow<Contato> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    SomUtil.tocarClique();
                    abrirModalContato(row.getItem());
                }
            });
            return row;
        });

        // Tecla Delete exclui os contatos selecionados
        tv.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DELETE && !tv.getSelectionModel().getSelectedItems().isEmpty()) {
                excluirSelecionados();
            }
        });

        return tv;
    }

    private HBox criarRodape() {
        lblContador = new Label("0 contatos");
        lblContador.getStyleClass().add("label-muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblDica = new Label("Dica: duplo clique para editar • Shift/Ctrl + Delete para excluir vários");
        lblDica.getStyleClass().add("label-muted");

        HBox footer = new HBox(10, lblContador, spacer, lblDica);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("footer-bar");
        return footer;
    }

    private void abrirConfiguracoes() {
        ModalConfiguracoesAgenda.abrir(primaryStage, perfilAtual, this::atualizarCabecalhoUsuario);
        atualizarCabecalhoUsuario();
    }

    private void recarregarPerfilDoBanco() {
        if (perfilDAO != null) {
            perfilAtual = perfilDAO.buscarPorId(usuarioId);
            atualizarCabecalhoUsuario();
        }
    }

    private void atualizarCabecalhoUsuario() {
        String nomeExibir = perfilAtual != null ? perfilAtual.getNomeParaExibir() : "Usuário";
        lblSaudacao.setText("Olá, " + nomeExibir + "!");
        lblSubtituloUsuario.setText("Agenda de Contatos • Tema " + TemaUtil.getTemaAtual().getNomeExibicao());
        lblBadgeStatus.setText("DB: " + Conexao.getDescricaoConexaoAtiva());

        if (avatarContainer != null) {
            StackPane novo = ModalConfiguracoesAgenda.criarAvatarCircular(
                    perfilAtual, perfilAtual != null ? perfilAtual.getFotoPerfil() : null, 46);
            avatarContainer.getChildren().setAll(novo.getChildren());
        }
    }

    private void carregarContatos() {
        try {
            List<Contato> lista = controller.listarContatos();
            masterData.setAll(lista);
            atualizarContador();
            atualizarEstadoBotoes();
        } catch (SQLException e) {
            SomUtil.tocarErro();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao carregar contatos", e.getMessage());
        }
    }

    private void atualizarContador() {
        int visiveis = filteredData != null ? filteredData.size() : masterData.size();
        int total = masterData.size();
        int sel = tabela != null ? tabela.getSelectionModel().getSelectedItems().size() : 0;

        String texto = (visiveis == total)
                ? total + (total == 1 ? " contato cadastrado" : " contatos cadastrados")
                : "Exibindo " + visiveis + " de " + total + " contatos";
        if (sel > 0) {
            texto += "  •  " + sel + (sel == 1 ? " selecionado" : " selecionados");
        }
        lblContador.setText(texto);
    }

    private void atualizarEstadoBotoes() {
        int qtdSel = tabela.getSelectionModel().getSelectedItems().size();
        btnEditar.setDisable(qtdSel != 1);
        btnExcluir.setDisable(qtdSel == 0);
        atualizarContador();
    }

    private void abrirModalContato(Contato existente) {
        boolean modoEdicao = (existente != null);

        Stage modal = new Stage();
        modal.initOwner(primaryStage);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle(modoEdicao ? "Editar Contato #" + existente.getId() : "Novo Contato");
        TemaUtil.aplicarIcone(modal);

        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.getStyleClass().add("agenda-root");

        Label lblTitulo = new Label(modoEdicao ? "✎ Editar Contato" : "＋ Novo Contato");
        lblTitulo.getStyleClass().add("title-section");

        TextField txtNome = new TextField(modoEdicao ? nuloParaVazio(existente.getNome()) : "");
        txtNome.setPromptText("Nome completo *");
        SomUtil.anexarSomDigitacao(txtNome);

        TextField txtIdade = new TextField(
                modoEdicao && existente.getIdade() != null ? String.valueOf(existente.getIdade()) : "");
        txtIdade.setPromptText("Idade (opcional, ex.: 21)");
        SomUtil.anexarSomDigitacao(txtIdade);
        txtIdade.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*")) {
                txtIdade.setText(newV.replaceAll("[^\\d]", ""));
            } else if (newV.length() > 3) {
                txtIdade.setText(newV.substring(0, 3));
            }
        });

        TextField txtCelular = new TextField(modoEdicao ? nuloParaVazio(existente.getCelular()) : "");
        txtCelular.setPromptText("(85) 99999-9999");
        SomUtil.anexarSomDigitacao(txtCelular);
        aplicarMascaraCelular(txtCelular);

        TextField txtEmail = new TextField(modoEdicao ? nuloParaVazio(existente.getEmail()) : "");
        txtEmail.setPromptText("exemplo@email.com");
        SomUtil.anexarSomDigitacao(txtEmail);

        Label lblErro = new Label("");
        lblErro.getStyleClass().add("mensagem-erro");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnCancelar);
        btnCancelar.setOnAction(e -> modal.close());

        Button btnSalvar = new Button(modoEdicao ? "💾 Salvar Alterações" : "✔ Cadastrar");
        btnSalvar.getStyleClass().add("btn-primary");
        btnSalvar.setDefaultButton(true);
        SomUtil.anexarSomBotao(btnSalvar);

        btnSalvar.setOnAction(e -> {
            String nome = txtNome.getText().trim();
            String idadeStr = txtIdade.getText().trim();
            String celular = txtCelular.getText().trim();
            String email = txtEmail.getText().trim();

            if (nome.isEmpty()) {
                SomUtil.tocarErro();
                lblErro.setText("O nome do contato é obrigatório.");
                txtNome.requestFocus();
                return;
            }

            Integer idade = null;
            if (!idadeStr.isEmpty()) {
                int val = Integer.parseInt(idadeStr);
                if (val < 0 || val > 150) {
                    SomUtil.tocarErro();
                    lblErro.setText("Informe uma idade entre 0 e 150.");
                    txtIdade.requestFocus();
                    return;
                }
                idade = val;
            }

            if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
                SomUtil.tocarErro();
                lblErro.setText("Formato de e-mail inválido.");
                txtEmail.requestFocus();
                return;
            }

            try {
                if (modoEdicao) {
                    existente.setNome(nome);
                    existente.setIdade(idade);
                    existente.setCelular(celular);
                    existente.setEmail(email);
                    controller.atualizarContato(existente);
                } else {
                    controller.adicionarContato(nome, idade, celular, email);
                }
                carregarContatos();
                modal.close();
            } catch (SQLException ex) {
                SomUtil.tocarErro();
                lblErro.setText("Erro no banco: " + ex.getMessage());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox botoes = new HBox(10, spacer, btnCancelar, btnSalvar);

        card.getChildren().addAll(
                lblTitulo,
                criarLabelCampo("Nome *"), txtNome,
                criarLabelCampo("Idade"), txtIdade,
                criarLabelCampo("Celular"), txtCelular,
                criarLabelCampo("E-mail"), txtEmail,
                lblErro,
                botoes
        );

        Scene scene = new Scene(card, 420, 430);
        TemaUtil.aplicarTema(scene);
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }

    private void excluirSelecionados() {
        List<Contato> selecionados = new ArrayList<>(tabela.getSelectionModel().getSelectedItems());
        if (selecionados.isEmpty()) return;

        SomUtil.tocarAtencao();

        String msg = selecionados.size() == 1
                ? "Deseja realmente excluir o contato \"" + selecionados.get(0).getNome() + "\"?"
                : "Deseja realmente excluir os " + selecionados.size() + " contatos selecionados?";

        Alert confirm = criarAlertaEstilizado(Alert.AlertType.CONFIRMATION, "Confirmar Exclusão", msg);
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                if (selecionados.size() == 1) {
                    controller.excluirContato(selecionados.get(0).getId());
                } else {
                    List<Integer> ids = new ArrayList<>();
                    for (Contato c : selecionados) ids.add(c.getId());
                    controller.excluirContatos(ids);
                }
                SomUtil.tocarClique();
                carregarContatos();
            } catch (SQLException e) {
                SomUtil.tocarErro();
                mostrarAlerta(Alert.AlertType.ERROR, "Erro ao excluir", e.getMessage());
            }
        }
    }

    private void mostrarSobre() {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Sobre — SDAMK Agenda V2",
                "SDAMK Studios — Agenda de Contatos (Versão 2.0)\n"
                        + "Stack: Java 21 + JavaFX 21.0.2 + MySQL (Híbrido)\n"
                        + "Tema ativo: " + TemaUtil.getTemaAtual().getNomeExibicao() + "\n"
                        + "Banco ativo: " + Conexao.getDescricaoConexaoAtiva());
    }

    private Alert criarAlertaEstilizado(Alert.AlertType tipo, String titulo, String conteudo) {
        Alert alert = new Alert(tipo);
        if (primaryStage != null && primaryStage.getScene() != null) { alert.initOwner(primaryStage); }
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(conteudo);
        if (alert.getDialogPane().getScene() != null) {
            TemaUtil.aplicarTema(alert.getDialogPane().getScene());
            if (alert.getDialogPane().getScene().getWindow() instanceof Stage s) {
                TemaUtil.aplicarIcone(s);
            }
        }
        return alert;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String conteudo) {
        criarAlertaEstilizado(tipo, titulo, conteudo).showAndWait();
    }

    private Label criarLabelCampo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("label-field");
        return l;
    }

    private void aplicarMascaraCelular(TextField campo) {
        final boolean[] atualizando = { false };
        campo.textProperty().addListener((obs, oldV, newV) -> {
            if (atualizando[0] || newV == null) return;
            atualizando[0] = true;
            try {
                String digitos = newV.replaceAll("\\D", "");
                if (digitos.length() > 11) digitos = digitos.substring(0, 11);

                String formatado;
                if (digitos.isEmpty()) {
                    formatado = "";
                } else if (digitos.length() <= 2) {
                    formatado = "(" + digitos;
                } else if (digitos.length() <= 6) {
                    formatado = "(" + digitos.substring(0, 2) + ") " + digitos.substring(2);
                } else if (digitos.length() <= 10) {
                    formatado = "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 6) + "-" + digitos.substring(6);
                } else {
                    formatado = "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 7) + "-" + digitos.substring(7);
                }
                campo.setText(formatado);
                campo.positionCaret(formatado.length());
            } finally {
                atualizando[0] = false;
            }
        });
    }

    private static boolean contem(String valor, String termo) {
        return valor != null && valor.toLowerCase().contains(termo);
    }

    private static String nuloParaVazio(String valor) {
        return valor == null ? "" : valor;
    }
}