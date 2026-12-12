package br.edu.modelo;

public class PerfilUsuario {

    private final int id;
    private final String login;
    private final String nome;
    private String nomeExibicao;
    private final String email;
    private byte[] fotoPerfil;

    public PerfilUsuario(int id, String login, String nome, String nomeExibicao, String email, byte[] fotoPerfil) {
        this.id = id;
        this.login = login;
        this.nome = nome;
        this.nomeExibicao = nomeExibicao;
        this.email = email;
        this.fotoPerfil = fotoPerfil;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public byte[] getFotoPerfil() { return fotoPerfil; }

    public void setNomeExibicao(String nomeExibicao) {
        this.nomeExibicao = nomeExibicao;
    }

    public void setFotoPerfil(byte[] fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public String getNomeParaExibir() {
        if (nomeExibicao != null && !nomeExibicao.isBlank()) return nomeExibicao.trim();
        if (nome != null && !nome.isBlank()) return nome.trim();
        if (login != null && !login.isBlank()) return login.trim();
        return "Usuário";
    }

    public String getIniciais() {
        String base = getNomeParaExibir().trim();
        if (base.isEmpty()) return "U";
        String[] partes = base.split("\\s+");
        if (partes.length >= 2) {
            return ("" + partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
        }
        return base.substring(0, Math.min(2, base.length())).toUpperCase();
    }
}