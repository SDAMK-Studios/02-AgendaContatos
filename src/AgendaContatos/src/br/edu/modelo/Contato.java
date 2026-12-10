package br.edu.modelo;

public class Contato {
	
	private int id;
	private String nome;
    private String celular;
    private String email;
    
    public Contato() {

	}
	
    public Contato(String nome, String celular, String email) {
		this.nome = nome;
		this.celular = celular;
		this.email = email;
	}
            
    public Contato(int id, String nome, String celular, String email) {
		super();
		this.id = id;
		this.nome = nome;
		this.celular = celular;
		this.email = email;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCelular() {
		return celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	@Override
	public String toString() {
		System.out.println("---------------------------------");
		return "Nome: " + nome + "\nCelular: " + celular + "\nEmail: " + email;
	}
}