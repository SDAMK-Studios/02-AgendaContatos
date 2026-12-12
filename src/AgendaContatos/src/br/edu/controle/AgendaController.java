package br.edu.controle;

import java.sql.SQLException;
import java.util.List;

import br.edu.dao.ContatoDAO;
import br.edu.modelo.Contato;

public class AgendaController {

    private final ContatoDAO contatoDAO;

    public AgendaController(ContatoDAO contatoDAO) {
        this.contatoDAO = contatoDAO;
    }

    public int getUsuarioId() {
        return contatoDAO.getUsuarioId();
    }

    public String obterNomeUsuario() throws SQLException {
        return contatoDAO.buscarNomeUsuario();
    }

    public boolean adicionarContato(Contato contato) throws SQLException {
        return contatoDAO.adicionar(contato);
    }

    public boolean adicionarContato(String nome, Integer idade, String celular, String email) throws SQLException {
        Contato contato = new Contato(nome, idade, celular, email);
        return contatoDAO.adicionar(contato);
    }

    // Sobrecarga mantida por compatibilidade com a view de console (AgendaView)
    public boolean adicionarContato(String nome, String celular, String email) throws SQLException {
        return adicionarContato(nome, null, celular, email);
    }

    public List<Contato> listarContatos() throws SQLException {
        return contatoDAO.listar();
    }

    public Contato buscarContatoPorId(int id) throws SQLException {
        return contatoDAO.buscarPorId(id);
    }

    // Alias mantido por compatibilidade com AgendaView
    public Contato pesquisarContatoPorId(int id) throws SQLException {
        return buscarContatoPorId(id);
    }

    public List<Contato> buscarContatosPorNome(String nome) throws SQLException {
        return contatoDAO.buscarPorNome(nome);
    }

    // Alias mantido por compatibilidade com AgendaView
    public List<Contato> pesquisarContatosPorNome(String nome) throws SQLException {
        return buscarContatosPorNome(nome);
    }

    public boolean atualizarContato(Contato contato) throws SQLException {
        return contatoDAO.atualizar(contato);
    }

    public boolean atualizarContato(int id, String nome, String celular, String email) throws SQLException {
        Contato contato = new Contato(id, nome, null, celular, email);
        return contatoDAO.atualizar(contato);
    }

    public boolean excluirContato(int id) throws SQLException {
        return contatoDAO.excluir(id);
    }

    public int excluirContatos(List<Integer> ids) throws SQLException {
        return contatoDAO.excluirMultiplos(ids);
    }
}