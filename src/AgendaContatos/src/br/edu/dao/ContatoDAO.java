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

    public ContatoDAO(Conexao conexao) {
        this.conexao = conexao;
    }
    
    private Connection obterConexao() throws SQLException {

        return conexao.getConexaoAgenda();
    }
	
	//INSERT
	public boolean adicionar(Contato contato) throws SQLException {

	    String sql = """
	            INSERT INTO tbContato (nome, cel, email)
	            VALUES (?, ?, ?)
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, contato.getNome());
	        stmt.setString(2, contato.getCelular());
	        stmt.setString(3, contato.getEmail());

	        return stmt.executeUpdate() > 0;
	    }
	}
	
	//SELECT
	public List<Contato> listar() throws SQLException {

	    List<Contato> contatos = new ArrayList<>();

	    String sql = """
	            SELECT id, nome, cel, email
	            FROM tbContato
	            ORDER BY nome
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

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

	    return contatos;
	}
	
	//SELECT (Buscar por ID)
	public Contato buscarPorId(int id) throws SQLException {

	    String sql = """
	            SELECT id, nome, cel, email
	            FROM tbContato
	            WHERE id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);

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
            WHERE nome LIKE ?
            ORDER BY nome, id
            """;

    try (Connection conn = obterConexao();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, "%" + nome + "%");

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
	            WHERE id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, contato.getNome());
	        stmt.setString(2, contato.getCelular());
	        stmt.setString(3, contato.getEmail());
	        stmt.setInt(4, contato.getId());

	        return stmt.executeUpdate() > 0;
	    }
	}
	
	//DELETE (Delerte por ID))
	public boolean excluir(int id) throws SQLException {

	    String sql = """
	            DELETE FROM tbContato
	            WHERE id = ?
	            """;

	    try (Connection conn = obterConexao();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);

	        return stmt.executeUpdate() > 0;
	    }
	}

}