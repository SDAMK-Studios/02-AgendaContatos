package br.edu.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.edu.conexao.Conexao;
import br.edu.modelo.Contato;

public class ContatoDAO {
	
	private final Conexao conexao;
    private final int usuarioId;

    // Construtor padrao (usa usuario_id = 1 / admin quando executado isoladamente)
    public ContatoDAO(Conexao conexao) {
        this(conexao, 1);
    }

    // Construtor com usuario_id especifico (garante privacidade por usuario logado)
    public ContatoDAO(Conexao conexao, int usuarioId) {
        this.conexao = conexao;
        this.usuarioId = usuarioId;
    }
    
    private Connection obterConexao() throws SQLException {
        return conexao.getConexaoAgenda();
    }
	
	//INSERT
	public boolean adicionar(Contato contato) throws SQLException {

	    String sql = """
	            INSERT INTO tbContato (usuario_id, nome, cel, email)
	            VALUES (?, ?, ?, ?)
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, usuarioId);
	        stmt.setString(2, contato.getNome());
	        stmt.setString(3, contato.getCelular());
	        stmt.setString(4, contato.getEmail());

	        return stmt.executeUpdate() > 0;
	    }
	}
	
	//SELECT
	public List<Contato> listar() throws SQLException {

	    List<Contato> contatos = new ArrayList<>();

	    String sql = """
	            SELECT id, nome, cel, email
	            FROM tbContato
	            WHERE usuario_id = ?
	            ORDER BY nome
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, usuarioId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                Contato contato = new Contato(
	                        rs.getInt("id"),
	                        rs.getString("nome"),
	                        rs.getString("cel"),
	                        rs.getString("email")
	                );
	                contatos.add(contato);
	            }
	        }
	    }

	    return contatos;
	}
	
	//SELECT (Buscar por ID)
	public Contato buscarPorId(int id) throws SQLException {

	    String sql = """
	            SELECT id, nome, cel, email
	            FROM tbContato
	            WHERE id = ? AND usuario_id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);
	        stmt.setInt(2, usuarioId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return new Contato(
	                        rs.getInt("id"),
	                        rs.getString("nome"),
	                        rs.getString("cel"),
	                        rs.getString("email")
	                );
	            }
	        }
	    }

	    return null;
	}
	
	//SELECT (Buscar por Nome)
	public List<Contato> buscarPorNome(String nome) throws SQLException {

        List<Contato> contatos = new ArrayList<>();

        String sql = """
                SELECT id, nome, cel, email
                FROM tbContato
                WHERE usuario_id = ? AND nome LIKE ?
                ORDER BY nome, id
                """;

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            stmt.setString(2, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Contato contato = new Contato(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("cel"),
                            rs.getString("email")
                    );
                    contatos.add(contato);
                }
            }
        }

        return contatos;
	}
	
	//UPDATE
	public boolean atualizar(Contato contato) throws SQLException {

	    String sql = """
	            UPDATE tbContato
	            SET nome = ?, cel = ?, email = ?
	            WHERE id = ? AND usuario_id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, contato.getNome());
	        stmt.setString(2, contato.getCelular());
	        stmt.setString(3, contato.getEmail());
	        stmt.setInt(4, contato.getId());
	        stmt.setInt(5, usuarioId);

	        return stmt.executeUpdate() > 0;
	    }
	}
	
	//DELETE (Excluir por ID)
	public boolean excluir(int id) throws SQLException {

	    String sql = """
	            DELETE FROM tbContato
	            WHERE id = ? AND usuario_id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);
	        stmt.setInt(2, usuarioId);

	        return stmt.executeUpdate() > 0;
	    }
	}
}