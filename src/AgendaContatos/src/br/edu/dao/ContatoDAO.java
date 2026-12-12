package br.edu.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import br.edu.conexao.Conexao;
import br.edu.modelo.Contato;

public class ContatoDAO {

    private final Conexao conexao;
    private final int usuarioId;

    // Construtor padrao (usuario_id = 1 / admin para testes diretos)
    public ContatoDAO(Conexao conexao) {
        this(conexao, 1);
    }

    // Construtor com usuario_id especifico (privacidade por conta)
    public ContatoDAO(Conexao conexao, int usuarioId) {
        this.conexao = conexao;
        this.usuarioId = usuarioId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    private Connection obterConexao() throws SQLException {
        return conexao.getConexaoAgenda();
    }

    // Busca o nome de exibicao do usuario logado (fallback para login)
    public String buscarNomeUsuario() throws SQLException {
        String sql = "SELECT nome, login FROM usuarios WHERE id = ?";

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String nome = rs.getString("nome");
                    if (nome != null && !nome.isBlank()) {
                        return nome.trim();
                    }
                    String login = rs.getString("login");
                    if (login != null && !login.isBlank()) {
                        return login.trim();
                    }
                }
            }
        }
        return "Usuário";
    }

    // INSERT
    public boolean adicionar(Contato contato) throws SQLException {
        String sql = """
                INSERT INTO tbContato (usuario_id, nome, idade, cel, email)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            stmt.setString(2, contato.getNome());
            if (contato.getIdade() == null) {
                stmt.setNull(3, Types.INTEGER);
            } else {
                stmt.setInt(3, contato.getIdade());
            }
            stmt.setString(4, contato.getCelular());
            stmt.setString(5, contato.getEmail());

            return stmt.executeUpdate() > 0;
        }
    }

    // SELECT (Listar todos do usuario)
    public List<Contato> listar() throws SQLException {
        List<Contato> contatos = new ArrayList<>();

        String sql = """
                SELECT id, nome, idade, cel, email
                FROM tbContato
                WHERE usuario_id = ?
                ORDER BY nome, id
                """;

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    contatos.add(mapearContato(rs));
                }
            }
        }
        return contatos;
    }

    // SELECT (Buscar por ID)
    public Contato buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT id, nome, idade, cel, email
                FROM tbContato
                WHERE id = ? AND usuario_id = ?
                """;

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearContato(rs);
                }
            }
        }
        return null;
    }

    // SELECT (Buscar por Nome)
    public List<Contato> buscarPorNome(String nome) throws SQLException {
        List<Contato> contatos = new ArrayList<>();

        String sql = """
                SELECT id, nome, idade, cel, email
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
                    contatos.add(mapearContato(rs));
                }
            }
        }
        return contatos;
    }

    // UPDATE
    public boolean atualizar(Contato contato) throws SQLException {
        String sql = """
                UPDATE tbContato
                SET nome = ?, idade = ?, cel = ?, email = ?
                WHERE id = ? AND usuario_id = ?
                """;

        try (Connection conn = obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, contato.getNome());
            if (contato.getIdade() == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, contato.getIdade());
            }
            stmt.setString(3, contato.getCelular());
            stmt.setString(4, contato.getEmail());
            stmt.setInt(5, contato.getId());
            stmt.setInt(6, usuarioId);

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE (Excluir um por ID)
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

    // DELETE (Excluir varios selecionados com Shift/Ctrl/Delete)
    public int excluirMultiplos(List<Integer> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        String sql = """
                DELETE FROM tbContato
                WHERE id = ? AND usuario_id = ?
                """;

        int removidos = 0;
        try (Connection conn = obterConexao()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (Integer id : ids) {
                    stmt.setInt(1, id);
                    stmt.setInt(2, usuarioId);
                    removidos += stmt.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return removidos;
    }

    private Contato mapearContato(ResultSet rs) throws SQLException {
        Object idadeObj = rs.getObject("idade");
        Integer idade = (idadeObj != null) ? ((Number) idadeObj).intValue() : null;

        return new Contato(
                rs.getInt("id"),
                rs.getString("nome"),
                idade,
                rs.getString("cel"),
                rs.getString("email")
        );
    }
}