package br.edu.conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InicializadorBanco {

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

            stmt.setString(1, "dbAgenda");

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
	
	public void criarBanco() throws SQLException {

	    String sql = """
	            CREATE DATABASE IF NOT EXISTS dbAgenda
	            CHARACTER SET utf8mb4
	            COLLATE utf8mb4_unicode_ci
	            """;

	    try (Connection conn = conexao.getConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.executeUpdate();

	        System.out.println("Banco de dados dbAgenda criado com sucesso!");
	    }
	}
	
	public boolean prepararBanco(boolean autorizarCriacao) throws SQLException {

	    if (bancoExiste()) {
	        System.out.println("Banco de dados dbAgenda encontrado!");
	        return true;
	    }

	    if (!autorizarCriacao) {
	        System.out.println("Criação do banco não autorizada.");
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

	        stmt.setString(1, "dbAgenda");
	        stmt.setString(2, "tbContato");

	        try (ResultSet rs = stmt.executeQuery()) {
	            return rs.next();
	        }
	    }
	}
	
	public void criarTabela() throws SQLException {

	    String sql = """
	            CREATE TABLE IF NOT EXISTS dbAgenda.tbContato (
	                id INT AUTO_INCREMENT PRIMARY KEY,
	                nome VARCHAR(100) NOT NULL,
	                cel VARCHAR(20),
	                email VARCHAR(100)
	            )
	            """;

	    try (Connection conn = conexao.getConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.executeUpdate();
	        System.out.println("Tabela tbContato criada(!");
	    }
	}
	
	public boolean prepararTabela(boolean autorizarCriacao)
	        throws SQLException {

	    if (tabelaExiste()) {
	        System.out.println("Tabela tbContato encontrada!");
	        return true;
	    }

	    if (!autorizarCriacao) {
	        System.out.println("Criação da tabela não autorizada.");
	        return false;
	    }

	    criarTabela();

	    return tabelaExiste();
	}
}