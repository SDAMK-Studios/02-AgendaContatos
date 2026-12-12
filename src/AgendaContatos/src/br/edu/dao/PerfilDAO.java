package br.edu.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import br.edu.conexao.Conexao;
import br.edu.modelo.PerfilUsuario;

/**
 * DAO responsavel por ler e atualizar nome_exibicao e foto_perfil (MEDIUMBLOB)
 * na tabela usuarios do banco unico sdamk_db.
 */
public class PerfilDAO {

    public PerfilUsuario buscarPorId(int usuarioId) {
        String sql = "SELECT id, login, nome, nome_exibicao, email, foto_perfil FROM usuarios WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new PerfilUsuario(
                            rs.getInt("id"),
                            rs.getString("login"),
                            rs.getString("nome"),
                            rs.getString("nome_exibicao"),
                            rs.getString("email"),
                            rs.getBytes("foto_perfil")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[AGENDA-PERFIL] Aviso ao carregar perfil: " + e.getMessage());
        }
        return new PerfilUsuario(usuarioId, "usuario", "Usuário", "Usuário", "", null);
    }

    public boolean atualizarPerfil(int usuarioId, String nomeExibicao, byte[] fotoPerfil) throws SQLException {
        String sql = "UPDATE usuarios SET nome_exibicao = ?, foto_perfil = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomeExibicao != null ? nomeExibicao.trim() : null);
            if (fotoPerfil != null && fotoPerfil.length > 0) {
                stmt.setBytes(2, fotoPerfil);
            } else {
                stmt.setNull(2, Types.LONGVARBINARY);
            }
            stmt.setInt(3, usuarioId);
            return stmt.executeUpdate() > 0;
        }
    }
}