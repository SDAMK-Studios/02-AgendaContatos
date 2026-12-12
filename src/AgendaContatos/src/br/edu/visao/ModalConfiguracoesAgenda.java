package br.edu.visao;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import br.edu.dao.PerfilDAO;
import br.edu.modelo.PerfilUsuario;
import br.edu.util.ImagemUtil;
import br.edu.util.SomUtil;
import br.edu.util.TemaUtil;
import br.edu.util.TemaUtil.Tema;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Modal de Configuracoes & Aparencia da 02-AgendaContatos (V2).
 * Sincroniza 5 temas, volume/mudo, nome_exibicao e foto 256x256px com MySQL + Preferences.
 */
public final class ModalConfiguracoesAgenda {

    private ModalConfiguracoesAgenda() {
    }

    public static void abrir(Window owner, PerfilUsuario perfil, Runnable onPerfilAtualizado) {
        Stage modal = new Stage();
        if (owner != null) {
            modal.initOwner(owner);
        }
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle("Configurações & Perfil — SDAMK Agenda");
        TemaUtil.aplicarIcone(modal);

        Integer usuarioId = (perfil != null && perfil.getId() > 0) ? perfil.getId() : null;
        byte[][] fotoSelecionada = new byte[][] { perfil != null ? perfil.getFotoPerfil() : null };

        VBox conteudo = new VBox(16);
        conteudo.setPadding(new Insets(20));
        conteudo.getStyleClass().add("agenda-root");

        // --- Cabecalho ---
        Label lblTitulo = new Label("⚙ Configurações & Aparência");
        lblTitulo.getStyleClass().add("title-main");
        Label lblSub = new Label("Alterações sincronizam automaticamente entre Login, Menu e Agenda.");
        lblSub.getStyleClass().add("subtitle");

        // --- Secao 1: 5 Temas ---
        VBox secTemas = new VBox(10);
        secTemas.getStyleClass().add("settings-section");

        Label lblTemas = new Label("🎨 Tema Visual (5 opções)");
        lblTemas.getStyleClass().add("title-section");

        FlowPane gridTemas = new FlowPane(10, 10);
        Map<Tema, VBox> cardsTema = new EnumMap<>(Tema.class);

        for (Tema tema : Tema.values()) {
            VBox card = criarCardTema(tema);
            cardsTema.put(tema, card);
            card.setOnMouseClicked(e -> {
                SomUtil.tocarClique();
                TemaUtil.definirTema(tema, usuarioId);
                atualizarSelecaoTemas(cardsTema, tema);
            });
            gridTemas.getChildren().add(card);
        }
        atualizarSelecaoTemas(cardsTema, TemaUtil.getTemaAtual());
        secTemas.getChildren().addAll(lblTemas, gridTemas);

        // --- Secao 2: Audio & Sons ---
        VBox secSom = new VBox(10);
        secSom.getStyleClass().add("settings-section");

        Label lblSom = new Label("🔊 Áudio & Efeitos Sonoros");
        lblSom.getStyleClass().add("title-section");

        Label lblVolValor = new Label("Volume: " + SomUtil.getVolumePercentual() + "%");
        lblVolValor.getStyleClass().add("label-field");

        Slider sliderVolume = new Slider(0, 100, SomUtil.getVolumePercentual());
        sliderVolume.setMaxWidth(Double.MAX_VALUE);

        ToggleButton btnMudo = new ToggleButton(SomUtil.isSilenciado() ? "🔇 Sons Silenciados" : "🔔 Sons Ativos");
        btnMudo.setSelected(SomUtil.isSilenciado());

        Button btnTestarSom = new Button("▶ Testar Som");
        btnTestarSom.getStyleClass().add("btn-secondary");

        Label lblFeedbackSom = new Label("");
        lblFeedbackSom.getStyleClass().add("label-muted");

        sliderVolume.valueProperty().addListener((obs, oldV, newV) -> {
            int pct = (int) Math.round(newV.doubleValue());
            lblVolValor.setText("Volume: " + pct + "%");
            SomUtil.aplicarConfiguracao(!btnMudo.isSelected(), pct / 100.0, true);
        });
        sliderVolume.setOnMouseReleased(e -> {
            SomUtil.definirESincronizar(!btnMudo.isSelected(), sliderVolume.getValue() / 100.0, usuarioId);
            SomUtil.tocarTeste();
        });

        btnMudo.setOnAction(e -> {
            boolean silenciado = btnMudo.isSelected();
            btnMudo.setText(silenciado ? "🔇 Sons Silenciados" : "🔔 Sons Ativos");
            SomUtil.definirESincronizar(!silenciado, sliderVolume.getValue() / 100.0, usuarioId);
            if (!silenciado) {
                SomUtil.tocarClique();
                lblFeedbackSom.setText("Efeitos sonoros ativados.");
            } else {
                lblFeedbackSom.setText("Efeitos sonoros silenciados.");
            }
        });

        btnTestarSom.setOnAction(e -> {
            if (!SomUtil.tocarTeste()) {
                lblFeedbackSom.setText("Desative o modo silenciado para ouvir o teste.");
            } else {
                lblFeedbackSom.setText("Som reproduzido a " + SomUtil.getVolumePercentual() + "%.");
            }
        });

        HBox linhaControlesSom = new HBox(10, btnMudo, btnTestarSom);
        linhaControlesSom.setAlignment(Pos.CENTER_LEFT);
        secSom.getChildren().addAll(lblSom, lblVolValor, sliderVolume, linhaControlesSom, lblFeedbackSom);

        // --- Secao 3: Perfil (Foto 256x256px + Nome de Exibicao) ---
        VBox secPerfil = new VBox(12);
        secPerfil.getStyleClass().add("settings-section");

        Label lblPerfil = new Label("👤 Perfil do Usuário");
        lblPerfil.getStyleClass().add("title-section");

        StackPane avatarPreview = criarAvatarCircular(perfil, fotoSelecionada[0], 72);

        Button btnEscolherFoto = new Button("📷 Alterar Foto");
        btnEscolherFoto.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnEscolherFoto);

        Button btnRemoverFoto = new Button("Remover");
        btnRemoverFoto.getStyleClass().add("btn-ghost");
        SomUtil.anexarSomBotao(btnRemoverFoto);

        Label lblDicaFoto = new Label("PNG/JPG • Recorte automático 256×256px");
        lblDicaFoto.getStyleClass().add("label-muted");

        VBox boxBotoesFoto = new VBox(6, new HBox(8, btnEscolherFoto, btnRemoverFoto), lblDicaFoto);
        boxBotoesFoto.setAlignment(Pos.CENTER_LEFT);

        HBox linhaFoto = new HBox(14, avatarPreview, boxBotoesFoto);
        linhaFoto.setAlignment(Pos.CENTER_LEFT);

        Label lblNomeExib = new Label("Nome de Exibição");
        lblNomeExib.getStyleClass().add("label-field");

        TextField txtNomeExib = new TextField(perfil != null ? perfil.getNomeParaExibir() : "");
        txtNomeExib.setPromptText("Como você quer ser chamado no Menu e na Agenda");
        SomUtil.anexarSomDigitacao(txtNomeExib);

        Label lblStatusPerfil = new Label("");
        lblStatusPerfil.getStyleClass().add("mensagem-info");

        btnEscolherFoto.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Selecionar Foto de Perfil");
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imagens (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
            File arquivo = fc.showOpenDialog(modal);
            if (arquivo != null) {
                try {
                    byte[] bytes256 = ImagemUtil.processarArquivoAvatar(arquivo);
                    fotoSelecionada[0] = bytes256;
                    atualizarAvatarPreview(avatarPreview, perfil, bytes256, 72);
                    lblStatusPerfil.getStyleClass().setAll("mensagem-info");
                    lblStatusPerfil.setText("Foto pronta (256×256px). Clique em 'Salvar Perfil' para gravar.");
                } catch (Exception ex) {
                    SomUtil.tocarErro();
                    lblStatusPerfil.getStyleClass().setAll("mensagem-erro");
                    lblStatusPerfil.setText("Erro na imagem: " + ex.getMessage());
                }
            }
        });

        btnRemoverFoto.setOnAction(e -> {
            fotoSelecionada[0] = null;
            atualizarAvatarPreview(avatarPreview, perfil, null, 72);
            lblStatusPerfil.getStyleClass().setAll("mensagem-info");
            lblStatusPerfil.setText("Foto removida. Clique em 'Salvar Perfil' para confirmar.");
        });

        Button btnSalvarPerfil = new Button("💾 Salvar Perfil");
        btnSalvarPerfil.getStyleClass().add("btn-primary");
        SomUtil.anexarSomBotao(btnSalvarPerfil);

        btnSalvarPerfil.setOnAction(e -> {
            if (perfil == null || perfil.getId() <= 0) {
                return;
            }
            String novoNome = txtNomeExib.getText().trim();
            if (novoNome.isEmpty()) {
                SomUtil.tocarErro();
                lblStatusPerfil.getStyleClass().setAll("mensagem-erro");
                lblStatusPerfil.setText("Informe um Nome de Exibição válido.");
                return;
            }
            try {
                PerfilDAO dao = new PerfilDAO();
                if (dao.atualizarPerfil(perfil.getId(), novoNome, fotoSelecionada[0])) {
                    perfil.setNomeExibicao(novoNome);
                    perfil.setFotoPerfil(fotoSelecionada[0]);
                    lblStatusPerfil.getStyleClass().setAll("mensagem-sucesso");
                    lblStatusPerfil.setText("✔ Perfil salvo e sincronizado no MySQL!");
                    if (onPerfilAtualizado != null) {
                        onPerfilAtualizado.run();
                    }
                }
            } catch (Exception ex) {
                SomUtil.tocarErro();
                lblStatusPerfil.getStyleClass().setAll("mensagem-erro");
                lblStatusPerfil.setText("Falha ao salvar perfil: " + ex.getMessage());
            }
        });

        secPerfil.getChildren().addAll(lblPerfil, linhaFoto, lblNomeExib, txtNomeExib, btnSalvarPerfil, lblStatusPerfil);

        // --- Rodape ---
        Button btnFechar = new Button("Fechar");
        btnFechar.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnFechar);
        btnFechar.setOnAction(e -> modal.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox rodape = new HBox(spacer, btnFechar);

        conteudo.getChildren().addAll(lblTitulo, lblSub, secTemas, secSom, secPerfil, new Separator(), rodape);

        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("agenda-root");

        Scene scene = new Scene(scroll, 560, 660);
        TemaUtil.aplicarTema(scene);
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }

    private static VBox criarCardTema(Tema tema) {
        HBox bolinhas = new HBox(6);
        bolinhas.setAlignment(Pos.CENTER_LEFT);
        bolinhas.getChildren().addAll(
                criarAmostraCor(tema.getCorPreviewFundo()),
                criarAmostraCor(tema.getCorPreviewPrimaria()),
                criarAmostraCor(tema.getCorPreviewAcento())
        );

        Label lblNome = new Label(tema.getNomeExibicao());
        lblNome.getStyleClass().add("label-field");

        Label lblDesc = new Label(tema.getDescricao());
        lblDesc.getStyleClass().add("label-muted");
        lblDesc.setWrapText(true);

        VBox card = new VBox(5, bolinhas, lblNome, lblDesc);
        card.setPrefWidth(150);
        card.getStyleClass().add("theme-card");
        return card;
    }

    private static Region criarAmostraCor(String hex) {
        Region r = new Region();
        r.setPrefSize(18, 18);
        r.setStyle("-fx-background-color: " + hex + "; -fx-background-radius: 9px; "
                + "-fx-border-color: rgba(255,255,255,0.35); -fx-border-radius: 9px; -fx-border-width: 1;");
        return r;
    }

    private static void atualizarSelecaoTemas(Map<Tema, VBox> cards, Tema ativo) {
        for (Map.Entry<Tema, VBox> entry : cards.entrySet()) {
            entry.getValue().getStyleClass().remove("theme-card-selected");
            if (entry.getKey() == ativo) {
                entry.getValue().getStyleClass().add("theme-card-selected");
            }
        }
    }

    public static StackPane criarAvatarCircular(PerfilUsuario perfil, byte[] fotoBytes, double tamanho) {
        StackPane container = new StackPane();
        container.setPrefSize(tamanho, tamanho);
        container.setMinSize(tamanho, tamanho);
        container.setMaxSize(tamanho, tamanho);
        container.getStyleClass().add("avatar-ring");
        atualizarAvatarPreview(container, perfil, fotoBytes, tamanho);
        return container;
    }

    private static void atualizarAvatarPreview(StackPane container, PerfilUsuario perfil, byte[] fotoBytes, double tamanho) {
        container.getChildren().clear();
        Image img = ImagemUtil.bytesParaFxImage(fotoBytes);
        if (img != null) {
            ImageView iv = new ImageView(img);
            double interno = tamanho - 4;
            iv.setFitWidth(interno);
            iv.setFitHeight(interno);
            iv.setPreserveRatio(false);
            iv.setClip(new Circle(interno / 2.0, interno / 2.0, interno / 2.0));
            container.getChildren().add(iv);
        } else {
            String iniciais = perfil != null ? perfil.getIniciais() : "U";
            Label lbl = new Label(iniciais);
            lbl.setStyle("-fx-font-size: " + Math.max(14, (int) (tamanho * 0.34)) + "px; -fx-font-weight: bold;");
            container.getChildren().add(lbl);
        }
    }
}