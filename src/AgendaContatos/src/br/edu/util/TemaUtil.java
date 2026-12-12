package br.edu.util;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.prefs.Preferences;

import br.edu.conexao.Conexao;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Engine de 5 Temas CSS + Sincronizacao Bidirecional (MySQL + Preferences)
 * da 02-AgendaContatos (V2).
 */
public final class TemaUtil {

    public enum Tema {
        SDAMK("SDAMK", "SDAMK", "Roxo royal, lavanda e dourado",
                "/themes/tema-sdamk.css", "#251542", "#8B5CF6", "#F5C542"),
        CLARO("CLARO", "Claro", "Branco limpo e cinza gelo",
                "/themes/tema-claro.css", "#F2F5FA", "#6D28D9", "#FFFFFF"),
        ESCURO("ESCURO", "Escuro", "Grafite e preto fosco moderno",
                "/themes/tema-escuro.css", "#151821", "#6366F1", "#38BDF8"),
        LUNA("LUNA", "Luna", "Azul-indigo noturno, lilas e prata",
                "/themes/tema-luna.css", "#192040", "#7C9CFF", "#D8B4FE"),
        MAGMA("MAGMA", "Magma", "Tons quentes ambar e dourado",
                "/themes/tema-magma.css", "#2A190D", "#F59E0B", "#FDE047");

        private final String codigo;
        private final String nomeExibicao;
        private final String descricao;
        private final String cssPath;
        private final String corPreviewFundo;
        private final String corPreviewPrimaria;
        private final String corPreviewAcento;

        Tema(String codigo, String nomeExibicao, String descricao, String cssPath,
             String corPreviewFundo, String corPreviewPrimaria, String corPreviewAcento) {
            this.codigo = codigo;
            this.nomeExibicao = nomeExibicao;
            this.descricao = descricao;
            this.cssPath = cssPath;
            this.corPreviewFundo = corPreviewFundo;
            this.corPreviewPrimaria = corPreviewPrimaria;
            this.corPreviewAcento = corPreviewAcento;
        }

        public String getCodigo() { return codigo; }
        public String getNomeExibicao() { return nomeExibicao; }
        public String getDescricao() { return descricao; }
        public String getCssPath() { return cssPath; }
        public String getCorPreviewFundo() { return corPreviewFundo; }
        public String getCorPreviewPrimaria() { return corPreviewPrimaria; }
        public String getCorPreviewAcento() { return corPreviewAcento; }

        public static Tema fromCodigo(String valor) {
            if (valor == null || valor.isBlank()) return SDAMK;
            String norm = valor.trim().toUpperCase();
            for (Tema t : values()) {
                if (t.codigo.equals(norm) || t.nomeExibicao.equalsIgnoreCase(norm)) {
                    return t;
                }
            }
            return SDAMK;
        }
    }

    private static final String BASE_CSS_PATH = "/themes/base.css";
    private static final String ICONE_SDAMK_PATH = "/icons/iconeSDAMK.jpg";

    private static final String PREFS_NODE = "br/edu/sdamk/studios/v2";
    private static final String KEY_TEMA_PREFERIDO = "tema_preferido";

    private static final Preferences PREFS = Preferences.userRoot().node(PREFS_NODE);
    private static final List<WeakReference<Scene>> CENAS_ATIVAS = new CopyOnWriteArrayList<>();

    private static volatile Tema temaAtual = Tema.fromCodigo(PREFS.get(KEY_TEMA_PREFERIDO, Tema.SDAMK.getCodigo()));
    private static volatile Image cacheIconeSdamk;

    private TemaUtil() {
    }

    public static Tema getTemaAtual() {
        return temaAtual;
    }

    public static void aplicarTema(Scene scene) {
        if (scene == null) return;
        registrarCena(scene);
        aplicarFolhasDeEstilo(scene, temaAtual);
    }

    public static void definirTema(Tema novoTema, Integer usuarioId) {
        if (novoTema == null) novoTema = Tema.SDAMK;
        temaAtual = novoTema;
        PREFS.put(KEY_TEMA_PREFERIDO, novoTema.getCodigo());
        atualizarTodasAsCenas();
        if (usuarioId != null && usuarioId > 0) {
            salvarPreferenciasNoBanco(usuarioId);
        }
    }

    public static void recarregarDoPreferences() {
        Tema temaSalvo = Tema.fromCodigo(PREFS.get(KEY_TEMA_PREFERIDO, Tema.SDAMK.getCodigo()));
        SomUtil.recarregarDoPreferences();
        if (temaSalvo != temaAtual) {
            temaAtual = temaSalvo;
            atualizarTodasAsCenas();
        }
    }

    public static void carregarPreferenciasDoBanco(int usuarioId) {
        if (usuarioId <= 0) return;

        String sql = "SELECT tema_preferido, sons_ativos, volume_sons FROM usuarios WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Tema novoTema = Tema.fromCodigo(rs.getString("tema_preferido"));
                    boolean sonsDb = rs.getObject("sons_ativos") != null ? rs.getBoolean("sons_ativos") : true;
                    double volDb = rs.getObject("volume_sons") != null ? rs.getDouble("volume_sons") : 0.75;

                    temaAtual = novoTema;
                    PREFS.put(KEY_TEMA_PREFERIDO, novoTema.getCodigo());
                    SomUtil.aplicarConfiguracao(sonsDb, volDb, true);
                    atualizarTodasAsCenas();
                }
            }
        } catch (SQLException e) {
            System.err.println("[AGENDA-TEMA] Aviso ao carregar preferencias do MySQL: " + e.getMessage());
        }
    }

    public static boolean salvarPreferenciasNoBanco(int usuarioId) {
        if (usuarioId <= 0) return false;

        String sql = "UPDATE usuarios SET tema_preferido = ?, sons_ativos = ?, volume_sons = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, temaAtual.getCodigo());
            stmt.setBoolean(2, SomUtil.isSonsAtivos());
            stmt.setDouble(3, SomUtil.getVolume());
            stmt.setInt(4, usuarioId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AGENDA-TEMA] Aviso ao salvar preferencias no MySQL: " + e.getMessage());
            return false;
        }
    }

    public static void aplicarIcone(Stage stage) {
        if (stage == null) return;
        Image icone = carregarIconeSdamk();
        if (icone != null) {
            stage.getIcons().setAll(icone);
        }
    }

    public static Image carregarIconeSdamk() {
        if (cacheIconeSdamk != null) return cacheIconeSdamk;

        try (InputStream is = TemaUtil.class.getResourceAsStream(ICONE_SDAMK_PATH)) {
            if (is != null) {
                cacheIconeSdamk = new Image(is);
                return cacheIconeSdamk;
            }
        } catch (Exception ignored) {
        }

        Path[] candidatos = new Path[] {
            Paths.get("resources", "icons", "iconeSDAMK.jpg"),
            Paths.get("..", "resources", "icons", "iconeSDAMK.jpg"),
            Paths.get("..", "..", "resources", "icons", "iconeSDAMK.jpg"),
            Paths.get("..", "..", "..", "01-SistemaLogin", "src", "main", "resources", "icons", "iconeSDAMK.jpg")
        };

        for (Path p : candidatos) {
            if (Files.isRegularFile(p)) {
                cacheIconeSdamk = new Image(p.toUri().toString());
                return cacheIconeSdamk;
            }
        }
        return null;
    }

    private static void registrarCena(Scene scene) {
        limparCenasColetadas();
        for (WeakReference<Scene> ref : CENAS_ATIVAS) {
            if (ref.get() == scene) return;
        }
        CENAS_ATIVAS.add(new WeakReference<>(scene));
    }

    private static void limparCenasColetadas() {
        Iterator<WeakReference<Scene>> it = CENAS_ATIVAS.iterator();
        while (it.hasNext()) {
            WeakReference<Scene> ref = it.next();
            if (ref.get() == null) CENAS_ATIVAS.remove(ref);
        }
    }

    private static void atualizarTodasAsCenas() {
        Runnable acao = () -> {
            limparCenasColetadas();
            for (WeakReference<Scene> ref : CENAS_ATIVAS) {
                Scene s = ref.get();
                if (s != null) aplicarFolhasDeEstilo(s, temaAtual);
            }
        };
        if (Platform.isFxApplicationThread()) {
            acao.run();
        } else {
            try {
                Platform.runLater(acao);
            } catch (IllegalStateException ignored) {
            }
        }
    }

    private static void aplicarFolhasDeEstilo(Scene scene, Tema tema) {
        String baseUrl = resolverUrlCss(BASE_CSS_PATH);
        String temaUrl = resolverUrlCss(tema.getCssPath());

        scene.getStylesheets().removeIf(css ->
                css.contains("/themes/base.css") || css.contains("/themes/tema-"));

        if (baseUrl != null) scene.getStylesheets().add(baseUrl);
        if (temaUrl != null) scene.getStylesheets().add(temaUrl);
    }

    private static String resolverUrlCss(String caminhoClasspath) {
        URL url = TemaUtil.class.getResource(caminhoClasspath);
        if (url != null) return url.toExternalForm();

        String relativo = caminhoClasspath.startsWith("/") ? caminhoClasspath.substring(1) : caminhoClasspath;
        Path[] candidatos = new Path[] {
            Paths.get("resources", relativo),
            Paths.get("..", "resources", relativo),
            Paths.get("..", "..", "resources", relativo),
            Paths.get("..", "..", "..", "01-SistemaLogin", "src", "main", "resources", relativo)
        };
        for (Path p : candidatos) {
            if (Files.isRegularFile(p)) {
                return p.toUri().toString();
            }
        }
        System.err.println("[AGENDA-TEMA] CSS nao encontrado: " + caminhoClasspath);
        return null;
    }
}