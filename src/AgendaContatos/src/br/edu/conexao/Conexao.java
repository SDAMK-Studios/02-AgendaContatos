package br.edu.conexao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gerenciador hibrido de conexoes MySQL da 02-AgendaContatos (V2).
 * Compartilha a mesma configuracao db.properties da 01-SistemaLogin (Opcao A:
 * Nuvem com timeout curto + fallback automatico para MySQL local).
 */
public class Conexao {

    public enum ModoConexao {
        NAO_DEFINIDO,
        NUVEM,
        LOCAL
    }

    private static final Properties CONFIG = carregarConfiguracoes();
    private static volatile ModoConexao modoAtivo = ModoConexao.NAO_DEFINIDO;

    public Conexao() {
    }

    private static Properties carregarConfiguracoes() {
        Properties props = new Properties();

        props.setProperty("db.cloud.enabled", "false");
        props.setProperty("db.cloud.host", "");
        props.setProperty("db.cloud.port", "3306");
        props.setProperty("db.cloud.database", "sdamk_db");
        props.setProperty("db.cloud.user", "");
        props.setProperty("db.cloud.password", "");
        props.setProperty("db.cloud.sslMode", "REQUIRED");
        props.setProperty("db.cloud.connectTimeoutMs", "3500");

        props.setProperty("db.local.host", "localhost");
        props.setProperty("db.local.port", "3306");
        props.setProperty("db.local.database", "sdamk_db");
        props.setProperty("db.local.user", "root");
        props.setProperty("db.local.password", "toor");

        Path[] caminhosBusca = new Path[] {
            Paths.get("db.properties"),
            Paths.get("..", "db.properties"),
            Paths.get("..", "..", "db.properties"),
            Paths.get("..", "..", "..", "01-SistemaLogin", "db.properties"),
            Paths.get(System.getProperty("user.home"), ".sdamk-studios", "db.properties")
        };

        for (Path caminho : caminhosBusca) {
            if (Files.isRegularFile(caminho)) {
                try (InputStream is = Files.newInputStream(caminho);
                     InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                    props.load(reader);
                    System.out.println("[AGENDA-DB] Configuracoes carregadas de: " + caminho.toAbsolutePath());
                    return props;
                } catch (IOException e) {
                    System.err.println("[AGENDA-DB] Aviso ao ler " + caminho + ": " + e.getMessage());
                }
            }
        }

        try (InputStream is = Conexao.class.getResourceAsStream("/db.properties")) {
            if (is != null) {
                try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                    props.load(reader);
                    System.out.println("[AGENDA-DB] Configuracoes carregadas do classpath (/db.properties).");
                    return props;
                }
            }
        } catch (IOException e) {
            System.err.println("[AGENDA-DB] Aviso ao ler /db.properties do classpath: " + e.getMessage());
        }

        System.out.println("[AGENDA-DB] Usando padrao local (localhost:3306/sdamk_db).");
        return props;
    }

    public static boolean isNuvemConfigurada() {
        boolean enabled = Boolean.parseBoolean(CONFIG.getProperty("db.cloud.enabled", "false").trim());
        String host = CONFIG.getProperty("db.cloud.host", "").trim();
        String user = CONFIG.getProperty("db.cloud.user", "").trim();
        return enabled && !host.isEmpty() && !user.isEmpty();
    }

    public static boolean isUsandoNuvem() {
        return modoAtivo == ModoConexao.NUVEM;
    }

    public static String getNomeBancoAtivo() {
        if (modoAtivo == ModoConexao.NUVEM) {
            return CONFIG.getProperty("db.cloud.database", "sdamk_db").trim();
        }
        return CONFIG.getProperty("db.local.database", "sdamk_db").trim();
    }

    public static String getDescricaoConexaoAtiva() {
        if (modoAtivo == ModoConexao.NUVEM) {
            return "Nuvem (" + CONFIG.getProperty("db.cloud.host") + ")";
        }
        if (modoAtivo == ModoConexao.LOCAL) {
            return "Local (" + CONFIG.getProperty("db.local.host") + ":" + CONFIG.getProperty("db.local.port") + ")";
        }
        return "Local (localhost:3306)";
    }

    private static String montarUrlNuvem(boolean incluirBanco) {
        String host = CONFIG.getProperty("db.cloud.host").trim();
        String port = CONFIG.getProperty("db.cloud.port", "3306").trim();
        String db = CONFIG.getProperty("db.cloud.database", "sdamk_db").trim();
        String sslMode = CONFIG.getProperty("db.cloud.sslMode", "REQUIRED").trim();
        String timeout = CONFIG.getProperty("db.cloud.connectTimeoutMs", "3500").trim();

        String base = "jdbc:mysql://" + host + ":" + port + (incluirBanco ? "/" + db : "/");
        return base + "?sslMode=" + sslMode
                + "&connectTimeout=" + timeout
                + "&socketTimeout=10000"
                + "&allowPublicKeyRetrieval=true"
                + "&useUnicode=true"
                + "&characterEncoding=UTF-8"
                + "&serverTimezone=America/Fortaleza";
    }

    private static String montarUrlLocal(boolean incluirBanco) {
        String host = CONFIG.getProperty("db.local.host", "localhost").trim();
        String port = CONFIG.getProperty("db.local.port", "3306").trim();
        String db = CONFIG.getProperty("db.local.database", "sdamk_db").trim();

        String base = "jdbc:mysql://" + host + ":" + port + (incluirBanco ? "/" + db : "/");
        return base + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&connectTimeout=3000"
                + "&socketTimeout=10000"
                + "&useUnicode=true"
                + "&characterEncoding=UTF-8"
                + "&serverTimezone=America/Fortaleza";
    }

    private static Connection abrirConexaoNuvem(boolean incluirBanco) throws SQLException {
        return DriverManager.getConnection(
                montarUrlNuvem(incluirBanco),
                CONFIG.getProperty("db.cloud.user").trim(),
                CONFIG.getProperty("db.cloud.password", ""));
    }

    private static Connection abrirConexaoLocal(boolean incluirBanco) throws SQLException {
        return DriverManager.getConnection(
                montarUrlLocal(incluirBanco),
                CONFIG.getProperty("db.local.user", "root").trim(),
                CONFIG.getProperty("db.local.password", "toor"));
    }

    public static Connection conectarServidor() throws SQLException {
        if (modoAtivo == ModoConexao.LOCAL) {
            return abrirConexaoLocal(false);
        }
        if (isNuvemConfigurada()) {
            try {
                Connection conn = abrirConexaoNuvem(true);
                modoAtivo = ModoConexao.NUVEM;
                return conn;
            } catch (SQLException e) {
                System.err.println("[AGENDA-DB] Falha na nuvem (" + e.getMessage() + "). Usando MySQL LOCAL.");
                modoAtivo = ModoConexao.LOCAL;
            }
        }
        Connection connLocal = abrirConexaoLocal(false);
        modoAtivo = ModoConexao.LOCAL;
        return connLocal;
    }

    public static Connection conectar() throws SQLException {
        if (modoAtivo == ModoConexao.LOCAL) {
            return abrirConexaoLocal(true);
        }
        if (isNuvemConfigurada()) {
            try {
                Connection conn = abrirConexaoNuvem(true);
                if (modoAtivo != ModoConexao.NUVEM) {
                    modoAtivo = ModoConexao.NUVEM;
                    System.out.println("[AGENDA-DB] Conectado ao MySQL na NUVEM: " + CONFIG.getProperty("db.cloud.host"));
                }
                return conn;
            } catch (SQLException e) {
                System.err.println("[AGENDA-DB] Falha na nuvem (" + e.getMessage() + "). Fallback para LOCAL.");
                modoAtivo = ModoConexao.LOCAL;
            }
        }
        Connection connLocal = abrirConexaoLocal(true);
        if (modoAtivo != ModoConexao.LOCAL) {
            modoAtivo = ModoConexao.LOCAL;
            System.out.println("[AGENDA-DB] Conectado ao MySQL LOCAL (" + CONFIG.getProperty("db.local.host") + ":" + CONFIG.getProperty("db.local.port") + ")");
        }
        return connLocal;
    }

    // Metodos de instancia mantidos por compatibilidade com a V1
    public Connection getConexao() throws SQLException {
        return conectarServidor();
    }

    public Connection getConexaoAgenda() throws SQLException {
        return conectar();
    }

    public boolean testarConexao() {
        try (Connection conexao = conectar()) {
            System.out.println("[AGENDA-DB] Conexao estabelecida: " + getDescricaoConexaoAtiva());
            return true;
        } catch (SQLException e) {
            System.err.println("[AGENDA-DB] Falha na conexao: " + e.getMessage());
            return false;
        }
    }

    public void verificarVersao() {
        try (Connection conexao = conectar()) {
            System.out.println("[AGENDA-DB] Versao do MySQL: " + conexao.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("[AGENDA-DB] Nao foi possivel verificar a versao do MySQL.");
        }
    }
}