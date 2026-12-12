package br.edu.modelo;

public class Contato {

    private int id;
    private String nome;
    private Integer idade;
    private String celular;
    private String email;

    // Construtor completo (com ID e idade)
    public Contato(int id, String nome, Integer idade, String celular, String email) {
        this.id = id;
        this.nome = nome;
        this.idade = idade;
        this.celular = celular;
        this.email = email;
    }

    // Construtor para novo contato (sem ID, com idade)
    public Contato(String nome, Integer idade, String celular, String email) {
        this.nome = nome;
        this.idade = idade;
        this.celular = celular;
        this.email = email;
    }

    // Construtores mantidos por compatibilidade com versoes anteriores
    public Contato(int id, String nome, String celular, String email) {
        this(id, nome, null, celular, email);
    }

    public Contato(String nome, String celular, String email) {
        this(nome, null, celular, email);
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

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getIdadeFormatada() {
        return idade == null ? "-" : String.valueOf(idade);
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
        return "Nome: " + nome
                + "\nIdade: " + getIdadeFormatada()
                + "\nCelular: " + (celular != null ? celular : "")
                + "\nEmail: " + (email != null ? email : "");
    }
}