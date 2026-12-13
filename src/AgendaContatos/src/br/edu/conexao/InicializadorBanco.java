package br.edu.conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBanco {

    private final Conexao conexao;

    public InicializadorBanco(Conexao conexao) {
        super();
        this.conexao = conexao;
    }

    public boolean bancoExiste() throws SQLException {
        try (Connection conn = conexao.getConexaoAgenda()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            if (Conexao.isUsandoNuvem()) {
                throw e;
            }
            String sql = """
                    SELECT SCHEMA_NAME
                    FROM INFORMATION_SCHEMA.SCHEMATA
                    WHERE SCHEMA_NAME = ?
                    """;
            try (Connection conn = conexao.getConexao();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, Conexao.getNomeBancoAtivo());
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public void criarBanco() throws SQLException {
        if (Conexao.isUsandoNuvem()) {
            return;
        }
        String nomeBanco = Conexao.getNomeBancoAtivo();
        String sql = "CREATE DATABASE IF NOT EXISTS `" + nomeBanco + "` "
                + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";

        try (Connection conn = conexao.getConexao();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Banco de dados " + nomeBanco + " criado com sucesso!");
        }
    }

    public boolean prepararBanco(boolean autorizarCriacao) throws SQLException {
        if (bancoExiste()) {
            return true;
        }
        if (!autorizarCriacao) {
            return false;
        }
        criarBanco();
        return bancoExiste();
    }

    public boolean tabelaExiste() throws SQLException {
        String sql = """
                SELECT TABLE_NAME
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = ?
                  AND TABLE_TYPE = 'BASE TABLE'
                """;

        try (Connection conn = conexao.getConexaoAgenda();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "tbContato");
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void criarTabela() throws SQLException {
        String sqlUsuarios = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    login VARCHAR(50) NOT NULL UNIQUE,
                    senha_hash VARCHAR(255) NULL,
                    nome VARCHAR(100) NOT NULL,
                    nome_exibicao VARCHAR(100) NULL,
                    email VARCHAR(150) NULL,
                    perfil VARCHAR(30) DEFAULT 'JOGADOR',
                    foto_perfil MEDIUMBLOB NULL,
                    tema_preferido VARCHAR(20) NOT NULL DEFAULT 'SDAMK',
                    sons_ativos BOOLEAN NOT NULL DEFAULT TRUE,
                    volume_sons DOUBLE NOT NULL DEFAULT 0.75,
                    google_id VARCHAR(100) NULL,
                    codigo_recuperacao VARCHAR(10) NULL,
                    expiracao_codigo DATETIME NULL,
                    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String sqlAdmin = """
                INSERT IGNORE INTO usuarios (id, login, senha_hash, nome, nome_exibicao, email, perfil)
                VALUES (1, 'admin', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4',
                        'Administrador', 'Administrador', 'admin@sdamk.com', 'ADMIN')
                """;

        String sqlContatos = """
                CREATE TABLE IF NOT EXISTS tbContato (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    usuario_id INT NOT NULL DEFAULT 1,
                    nome VARCHAR(100) NOT NULL,
                    idade INT NULL,
                    cel VARCHAR(30),
                    email VARCHAR(120),
                    CONSTRAINT fk_contato_usuario
                        FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                        ON DELETE CASCADE
                )
                """;

        try (Connection conn = conexao.getConexaoAgenda();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sqlUsuarios);
            stmt.executeUpdate(sqlAdmin);
            stmt.executeUpdate(sqlContatos);
            System.out.println("Tabela tbContato verificada/criada no banco " + conn.getCatalog() + "!");
        }
    }

    public void garantirColunaIdade() throws SQLException {
        String sqlCheck = """
                SELECT COLUMN_NAME
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'tbContato'
                  AND COLUMN_NAME = 'idade'
                """;

        try (Connection conn = conexao.getConexaoAgenda();
             PreparedStatement stmt = conn.prepareStatement(sqlCheck);
             ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                try (Statement alter = conn.createStatement()) {
                    alter.executeUpdate("ALTER TABLE tbContato ADD COLUMN idade INT NULL AFTER nome");
                    System.out.println("Coluna idade adicionada na tabela tbContato!");
                }
            }
        }
    }

    public boolean prepararTabela(boolean autorizarCriacao) throws SQLException {
        if (tabelaExiste()) {
            garantirColunaIdade();
            return true;
        }
        if (!autorizarCriacao) {
            return false;
        }
        criarTabela();
        return tabelaExiste();
    }
}
