package br.edu.conexao;

import java.sql.Connection;		//Representa uma conexão com o banco.
import java.sql.DriverManager;	//Permite estabelecer conexões JDBC.
import java.sql.SQLException;	//Representa erros relacionados ao acesso ao banco.

public class Conexao {
	
	private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String BANCO = "sdamk_db";
    private static final String PARAMETROS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    private static final String USUARIO = "root";
    private static final String SENHA = "toor";
    
    public Connection getConexao() throws SQLException {
    	return DriverManager.getConnection(URL + PARAMETROS, USUARIO, SENHA);
    }
    
    public Connection getConexaoAgenda() throws SQLException {
    	String urlAgenda = URL + BANCO + PARAMETROS;
    	return DriverManager.getConnection(urlAgenda, USUARIO, SENHA);
    }
    
    public boolean testarConexao() {
        try (Connection conexao = getConexao()) {
            System.out.println("Conexão com MySQL estabelecida!");
            return true;

        } catch (SQLException e) {
            System.out.println("Falha na conexão com MySQL!");
            System.out.println("Motivo: " + e.getMessage());
            return false;
        }
    }
    
    public void verificarVersao() {
        try (Connection conexao = getConexao()) {
            String versao = conexao.getMetaData().getDatabaseProductVersion();
            System.out.println("Versão do MySQL: " + versao);

        } catch (SQLException e) {
            System.out.println("Não foi possível verificar a versão do MySQL.");
        }
    }
}