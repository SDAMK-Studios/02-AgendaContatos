package br.edu.controle;

import java.sql.SQLException;
import java.util.List;

import br.edu.dao.ContatoDAO;
import br.edu.modelo.Contato;
import br.edu.visao.AgendaView;

public class AgendaController {

    private final ContatoDAO dao;

    public AgendaController(ContatoDAO dao) {
        this.dao = dao;
    }
    
    //CREATE
    public boolean adicionarContato(Contato contato) throws SQLException {
        return dao.adicionar(contato);
    }
    
    //READ - Listar
    public List<Contato> listarContatos() throws SQLException {
    	return dao.listar();
    }
    
    //READ - Pesquisar por ID
    public Contato pesquisarContatoPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }
    
    //READ - Pesquisar por NOME
    public List<Contato> pesquisarContatosPorNome(String nome) throws SQLException {
        return dao.buscarPorNome(nome);
    }
    
    //UPDATE - Atualizar por ID
    public boolean atualizarContato(Contato contato) throws SQLException {
        return dao.atualizar(contato);
    }
    
    //DELETE- Excluir por ID
    public boolean excluirContato(int id) throws SQLException {
        return dao.excluir(id);
    }

}