package br.edu.conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InicializadorBanco {

    private static final String NOME_BANCO = "sdamk_db";
    private final Conexao conexao;

    public InicializadorBanco(Conexao conexao) {
        super();
        this.conexao = conexao;
    }

    public boolean bancoExiste() throws SQLException {
        String sql = """
                SELECT SCHEMA_NAME
                FROM INFORMATION_SCHEMA.SCHEMATA
                WHERE SCHEMA_NAME = ?
                """;

        try (Connection conn = conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, NOME_BANCO);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void criarBanco() throws SQLException {
        String sql = """
                CREATE DATABASE IF NOT EXISTS sdamk_db
                CHARACTER SET utf8mb4
                COLLATE utf8mb4_unicode_ci
                """;

        try (Connection conn = conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();
            System.out.println("Banco de dados sdamk_db criado com sucesso!");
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
                WHERE TABLE_SCHEMA = ?
                  AND TABLE_NAME = ?
                  AND TABLE_TYPE = 'BASE TABLE'
                """;

        try (Connection conn = conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, NOME_BANCO);
            stmt.setString(2, "tbContato");

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void criarTabela() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS sdamk_db.tbContato (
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

        try (Connection conn = conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();
            System.out.println("Tabela tbContato criada!");
        }
    }

    public void garantirColunaIdade() throws SQLException {
        String sqlCheck = """
                SELECT COLUMN_NAME
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = ?
                  AND TABLE_NAME = 'tbContato'
                  AND COLUMN_NAME = 'idade'
                """;

        try (Connection conn = conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sqlCheck)) {

            stmt.setString(1, NOME_BANCO);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement alter = conn.prepareStatement(
                            "ALTER TABLE sdamk_db.tbContato ADD COLUMN idade INT NULL AFTER nome")) {
                        alter.executeUpdate();
                        System.out.println("Coluna idade adicionada na tabela tbContato!");
                    }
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