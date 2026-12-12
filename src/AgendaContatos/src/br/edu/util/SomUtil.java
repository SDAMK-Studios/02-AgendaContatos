package br.edu.util;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.prefs.Preferences;

import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;

/**
 * Motor de efeitos sonoros MP3 da 02-AgendaContatos (V2).
 * Sincronizado com o 01-SistemaLogin via Preferences ("br/edu/sdamk/studios/v2") + MySQL.
 */
public final class SomUtil {

    public enum Efeito {
        CLIQUE("/sounds/clique.mp3", 1.00),
        DIGITACAO("/sounds/cliquealternativo.mp3", 0.35),
        ATENCAO("/sounds/atencao.mp3", 0.90),
        ERRO("/sounds/erro.mp3", 0.95);

        private final String recurso;
        private final double multiplicadorVolume;

        Efeito(String recurso, double multiplicadorVolume) {
            this.recurso = recurso;
            this.multiplicadorVolume = multiplicadorVolume;
        }

        public String getRecurso() {
            return recurso;
        }

        public double getMultiplicadorVolume() {
            return multiplicadorVolume;
        }
    }

    private static final String PREFS_NODE = "br/edu/sdamk/studios/v2";
    private static final String KEY_SONS_ATIVOS = "sons_ativos";
    private static final String KEY_VOLUME_SONS = "volume_sons";

    private static final long DEBOUNCE_DIGITACAO_MS = 35L;

    private static final Preferences PREFS = Preferences.userRoot().node(PREFS_NODE);
    private static final Map<Efeito, AudioClip> CACHE = new EnumMap<>(Efeito.class);

    private static volatile boolean sonsAtivos = PREFS.getBoolean(KEY_SONS_ATIVOS, true);
    private static volatile double volume = limitarVolume(PREFS.getDouble(KEY_VOLUME_SONS, 0.75));
    private static volatile long ultimoSomDigitacaoMs = 0L;
    private static volatile boolean audioIndisponivelLogado = false;

    private SomUtil() {
    }

    public static void preCarregar() {
        for (Efeito efeito : Efeito.values()) {
            obterClip(efeito);
        }
    }

    public static void recarregarDoPreferences() {
        sonsAtivos = PREFS.getBoolean(KEY_SONS_ATIVOS, true);
        volume = limitarVolume(PREFS.getDouble(KEY_VOLUME_SONS, 0.75));
    }

    public static boolean isSonsAtivos() {
        return sonsAtivos;
    }

    public static boolean isSilenciado() {
        return !sonsAtivos;
    }

    public static double getVolume() {
        return volume;
    }

    public static int getVolumePercentual() {
        return (int) Math.round(volume * 100.0);
    }

    public static void aplicarConfiguracao(boolean ativo, double novoVolume, boolean salvarLocal) {
        sonsAtivos = ativo;
        volume = limitarVolume(novoVolume);
        if (salvarLocal) {
            PREFS.putBoolean(KEY_SONS_ATIVOS, sonsAtivos);
            PREFS.putDouble(KEY_VOLUME_SONS, volume);
        }
    }

    public static void setSonsAtivos(boolean ativo) {
        aplicarConfiguracao(ativo, volume, true);
    }

    public static void setVolume(double novoVolume) {
        aplicarConfiguracao(sonsAtivos, novoVolume, true);
    }

    public static void definirESincronizar(boolean ativo, double novoVolume, Integer usuarioId) {
        aplicarConfiguracao(ativo, novoVolume, true);
        if (usuarioId != null && usuarioId > 0) {
            TemaUtil.salvarPreferenciasNoBanco(usuarioId);
        }
    }

    public static void tocarClique() {
        tocar(Efeito.CLIQUE);
    }

    public static void tocarDigitacao() {
        if (!sonsAtivos || volume <= 0.001) {
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora - ultimoSomDigitacaoMs < DEBOUNCE_DIGITACAO_MS) {
            return;
        }
        ultimoSomDigitacaoMs = agora;
        tocar(Efeito.DIGITACAO);
    }

    public static void tocarAtencao() {
        tocar(Efeito.ATENCAO);
    }

    public static void tocarErro() {
        tocar(Efeito.ERRO);
    }

    public static boolean tocarTeste() {
        if (!sonsAtivos) {
            return false;
        }
        tocar(Efeito.CLIQUE);
        return true;
    }

    public static void tocar(Efeito efeito) {
        if (efeito == null || !sonsAtivos || volume <= 0.001) {
            return;
        }
        try {
            AudioClip clip = obterClip(efeito);
            if (clip != null) {
                clip.play(limitarVolume(volume * efeito.getMultiplicadorVolume()));
            }
        } catch (Exception e) {
            if (!audioIndisponivelLogado) {
                audioIndisponivelLogado = true;
                System.err.println("[AGENDA-SOM] Aviso ao reproduzir audio: " + e.getMessage());
            }
        }
    }

    public static void anexarSomDigitacao(TextInputControl campo) {
        if (campo == null) {
            return;
        }
        campo.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String ch = event.getCharacter();
            if (ch != null && !ch.isEmpty() && ch.charAt(0) >= 32) {
                tocarDigitacao();
            }
        });
    }

    public static void anexarSomBotao(ButtonBase botao) {
        if (botao == null) {
            return;
        }
        botao.addEventFilter(ActionEvent.ACTION, event -> tocarClique());
    }

    private static synchronized AudioClip obterClip(Efeito efeito) {
        if (CACHE.containsKey(efeito)) {
            return CACHE.get(efeito);
        }
        try {
            String mediaUrl = resolverUrlRecurso(efeito.getRecurso());
            if (mediaUrl == null) {
                System.err.println("[AGENDA-SOM] Som nao encontrado: " + efeito.getRecurso());
                CACHE.put(efeito, null);
                return null;
            }
            AudioClip clip = new AudioClip(mediaUrl);
            CACHE.put(efeito, clip);
            return clip;
        } catch (Throwable t) {
            if (!audioIndisponivelLogado) {
                audioIndisponivelLogado = true;
                System.err.println("[AGENDA-SOM] Aviso ao carregar " + efeito.getRecurso() + ": " + t.getMessage());
            }
            CACHE.put(efeito, null);
            return null;
        }
    }

    private static String resolverUrlRecurso(String caminhoClasspath) {
        URL url = SomUtil.class.getResource(caminhoClasspath);
        if (url != null) {
            return url.toExternalForm();
        }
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
        return null;
    }

    private static double limitarVolume(double v) {
        if (Double.isNaN(v) || v < 0.0) {
            return 0.0;
        }
        if (v > 1.0) {
            return 1.0;
        }
        return v;
    }
}