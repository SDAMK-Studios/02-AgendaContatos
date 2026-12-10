package br.edu.principal;

import java.sql.SQLException;
import java.util.Scanner;

import br.edu.conexao.Conexao;
import br.edu.conexao.InicializadorBanco;
import br.edu.controle.AgendaController;
import br.edu.dao.ContatoDAO;
import br.edu.visao.AgendaView;

public class Principal {

    public static void main(String[] args) {

        Conexao conexao = new Conexao();

        InicializadorBanco inicializador = new InicializadorBanco(conexao);

        Scanner sc = new Scanner(System.in);

        AgendaView view = new AgendaView(sc);

        try {
            // Verificar o banco de dados
            if (!inicializador.bancoExiste()) {

                boolean autorizacao = view.confirmarCriacaoBanco();
                if (!inicializador.prepararBanco(autorizacao)) {
                    System.out.println("Inicialização interrompida.");
                    return;
                }
            }
            // Verificar a tabela
            if (!inicializador.tabelaExiste()) {

                boolean autorizacao = view.confirmarCriacaoTabela();
                if (!inicializador.prepararTabela(autorizacao)) {
                    System.out.println("Inicialização interrompida.");
                    return;
                }
            }

            // Inicializar o DAO
            ContatoDAO dao = new ContatoDAO(conexao);

            // Inicializar o Controller
            AgendaController controller = new AgendaController(dao);

            // Associar o Controller à View
            view.setController(controller);

            // Iniciar a aplicação
            view.iniciar();

        } catch (SQLException e) {
            System.out.println("Erro na inicialização: " + e.getMessage());
        }
    }
}