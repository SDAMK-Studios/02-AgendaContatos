package br.edu.visao;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import br.edu.controle.AgendaController;
import br.edu.modelo.Contato;

public class AgendaView {

    private Scanner sc;
    private AgendaController controller;

    public AgendaView(Scanner sc) {
        this.sc = sc;
    }
    
    public AgendaView(Scanner sc, AgendaController controller) {
        this.sc = sc;
        this.controller = controller;
    }
    
    public void setController(AgendaController controller) {
        this.controller = controller;
    }
    
    public void mostrarInicializacao() {

        System.out.println("================================");
        System.out.println("       AGENDA DE CONTATOS       ");
        System.out.println("================================");
    }

    public void mostrarMenu() {

        System.out.println();
        System.out.println("1 - Adicionar contato");
        System.out.println("2 - Listar contatos");
        System.out.println("3 - Procurar contato");
        System.out.println("4 - Alterar contato");
        System.out.println("5 - Excluir contato");
        System.out.println("6 - Sair");
        System.out.println("7 - Sobre");
    }
    
    public int selecionarTipoPesquisa() {

        System.out.println("\n=== LOCALIZAR CONTATO ===");
        System.out.println("1 - Buscar por ID");
        System.out.println("2 - Buscar por nome");
        System.out.println("0 - Voltar");

        System.out.print("Escolha uma opção: ");

        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public int selecionarOpcao() {

        System.out.print("Escolha uma opção: ");

        int opcao = sc.nextInt();
        sc.nextLine();

        return opcao;
    }
    
    public int lerIdContato() {

        System.out.print("Informe o ID do contato: ");

        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    public Contato localizarContato() throws SQLException {

        int tipo = selecionarTipoPesquisa();

        if (tipo == 0) {
            return null;
        }

        if (tipo == 1) {

            int id = lerIdContato();

            if (id <= 0) {
                mostrarMensagem("ID inválido!");
                return null;
            }

            Contato contato = controller.pesquisarContatoPorId(id);

            mostrarResultadoPesquisa(contato);

            return contato;
        }

        if (tipo == 2) {

            System.out.print("Informe o nome: ");
            String nome = sc.nextLine().trim();

            if (nome.isEmpty()) {
                mostrarMensagem("Nome não pode ser vazio!");
                return null;
            }

            List<Contato> contatos = controller.pesquisarContatosPorNome(nome);

            if (contatos.isEmpty()) {
                mostrarMensagem("Nenhum contato encontrado!");
                return null;
            }

            mostrarContatos(contatos);
            System.out.print( "Informe o ID do contato desejado (0 para voltar): ");
            int id;

            try {
                id = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                mostrarMensagem("ID inválido!");
                return null;
            }

            if (id == 0) {
                return null;
            }

            for (Contato contato : contatos) {

                if (contato.getId() == id) {
                    return contato;
                }
            }

            mostrarMensagem("ID não encontrado nos resultados!");
            return null;
        }

        mostrarMensagem("Opção inválida!");

        return null;
    }
    
    public void iniciar() {

        mostrarInicializacao();
        int opcao;

        do {
            mostrarMenu();
            opcao = selecionarOpcao();

            switch (opcao) {

                case 1 -> executarInclusao();
                case 2 -> executarListagem();
                case 3 -> executarPesquisa();
                case 4 -> executarAtualizacao();
                case 5 -> executarExclusao();
                case 6 -> {if (executarSaida()) return;}
                case 7 -> mostrarSobre();
                default -> mostrarMensagem("Opção inválida!");
            }

        } while (true);
    }
    
    public void mostrarEncerramento() {

        System.out.println();
        System.out.println("Encerrando a Agenda de Contatos...");
        System.out.println("Até a próxima!");
    }
    
    public void mostrarSobre() {

        System.out.println();
        System.out.println("=== SOBRE O SISTEMA ===");
        System.out.println("Aplicação: Agenda de Contatos");
        System.out.println("Versão: V10.0.0");
        System.out.println("Linguagem: Java");
        System.out.println("Arquitetura: MVC");
        System.out.println("Persistência: DAO / JDBC / MySQL");
    }
    
    //Inclusão
    public void executarInclusao() {

	    Contato contato = lerContato();
	
	    try {
	
	        boolean cadastrado = controller.adicionarContato(contato);
	
	        if (cadastrado)  mostrarMensagem("Contato adicionado com sucesso!");
	
	        else mostrarMensagem("Não foi possível adicionar o contato.");
	
	    } catch (SQLException e) {
	        mostrarMensagem("Erro ao adicionar contato: " + e.getMessage());
	    }
	}
    
    //Listagem
    public void executarListagem() {

	    try {
	
	        List<Contato> contatos = controller.listarContatos();
	        mostrarContatos(contatos);
	
	    } catch (SQLException e) {
		        mostrarMensagem("Erro ao listar contatos: " + e.getMessage());
	    }
	}
    
    //Pesquisa
    public void executarPesquisa() {

	    int tipo = selecionarTipoPesquisa();
	
	    try {
	
	        if (tipo == 0) {
	            return;
	        }
	
	        if (tipo == 1) {
	
	            int id = lerIdContato();
	
	            if (id <= 0) {
	                mostrarMensagem("ID inválido!");
	                return;
	            }
	
	            Contato contato = controller.pesquisarContatoPorId(id);
	
	            mostrarResultadoPesquisa(contato);
	
	        } else if (tipo == 2) {
	
	            System.out.print("Informe o nome: ");
	            String nome = sc.nextLine().trim();
	
	            if (nome.isEmpty()) {
	                mostrarMensagem("Nome não pode ser vazio!");
	                return;
	            }
	
	            List<Contato> contatos = controller.pesquisarContatosPorNome(nome);
	
	            mostrarContatos(contatos);
	
	        } else {
	
	            mostrarMensagem("Opção inválida!");
	        }
	
	    } catch (SQLException e) {
	
	        mostrarMensagem("Erro ao pesquisar contato: " + e.getMessage());
	    }
	}
    
    //Atualização
    public void executarAtualizacao() {

	    try {
	
	        Contato contato = localizarContato();
	
	        if (contato == null) {
	            return;
	        }
	
	        Contato novosDados = lerDadosAtualizacao();
	
	        contato.setNome(novosDados.getNome());
	        contato.setCelular(novosDados.getCelular());
	        contato.setEmail(novosDados.getEmail());
	
	        boolean atualizado =
	                controller.atualizarContato(contato);
	
	        if (atualizado) {
	            mostrarMensagem("Contato atualizado com sucesso!");
	        } else {
	            mostrarMensagem("Não foi possível atualizar o contato.");
	        }
	
	    } catch (SQLException e) {
	        mostrarMensagem("Erro ao atualizar contato: " + e.getMessage());
	    }
    }
    
    //Exclusão
    public void executarExclusao() {

	    try {
	
	        Contato contato = localizarContato();
	
	        if (contato == null) {
	            return;
	        }
	
	        if (!confirmarExclusao()) {
	            mostrarMensagem("Exclusão cancelada.");
	            return;
	        }
	
	        boolean excluido = controller.excluirContato(contato.getId());
	
	        if (excluido) {
	            mostrarMensagem("Contato excluído com sucesso!");
	        } else {
	            mostrarMensagem("Não foi possível excluir o contato.");
	        }
	
	    } catch (SQLException e) {
	
	        mostrarMensagem("Erro ao excluir contato: " + e.getMessage());
	    }
	}
    
    public Contato lerContato() {

        System.out.println("=== ADICIONAR CONTATO ===");

        System.out.print("Digite o nome: ");
        String nome = sc.nextLine();

        System.out.print("Digite o celular: ");
        String celular = sc.nextLine();

        System.out.print("Digite o email: ");
        String email = sc.nextLine();

        return new Contato(nome, celular, email);
    }
    
    public String lerNomePesquisa() {

        System.out.println("\n=== PESQUISAR CONTATO ===");

        System.out.print("Digite o nome do contato: ");

        return sc.nextLine();
    }
    
    public Contato lerDadosAtualizacao() {

        System.out.println("\n=== NOVOS DADOS ===");

        System.out.print("Novo nome: ");
        String nome = sc.nextLine();

        System.out.print("Novo celular: ");
        String celular = sc.nextLine();

        System.out.print("Novo email: ");
        String email = sc.nextLine();

        return new Contato(nome, celular, email);
    }
    
    public void mostrarMensagem(String mensagem) {

        System.out.println(mensagem);
    }
    
    public void mostrarContatos(List<Contato> contatos) {

        System.out.println("\n=== LISTA DE CONTATOS ===");

        if (contatos.isEmpty()) {
            mostrarMensagem("Nenhum contato cadastrado.");
            return;
        }

        for (Contato contato : contatos) {
            System.out.println(contato);
        }
    }
    
    public void mostrarResultadoPesquisa(Contato contato) {

        if (contato == null) {

            mostrarMensagem("Contato não encontrado.");

        } else {

            System.out.println("\nContato encontrado:");
            System.out.println(contato);
        }
    }
    
    public boolean confirmarExclusao() {

        System.out.print("Deseja realmente excluir? (S/N): ");

        String resposta = sc.nextLine();

        return resposta.equalsIgnoreCase("S");
    }
    
    public boolean executarSaida() {

        mostrarEncerramento();

        return true;
    }
    
    public boolean confirmarCriacaoBanco() {

        System.out.print("O banco dbAgenda não existe. Deseja criá-lo? (S/N): ");

        String resposta = sc.nextLine();

        return resposta.trim().equalsIgnoreCase("S");
    }
    
    public boolean confirmarCriacaoTabela() {

        System.out.print("A tabela tbContato não existe. Deseja criá-la? (S/N): ");

        String resposta = sc.nextLine();

        return resposta.trim().equalsIgnoreCase("S");
    }
    
}