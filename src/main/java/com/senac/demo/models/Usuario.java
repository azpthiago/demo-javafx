package com.senac.demo.models;

// Classe modelo (Model) que representa um usuário do sistema.
// Cada objeto desta classe corresponde a uma linha da tabela "usuario" no banco de dados.
// Modelos não têm lógica de negócio — servem apenas para transportar dados entre camadas.
public class Usuario {

    // Atributos privados — cada um mapeia uma coluna da tabela "usuario"
    private Integer idUsuario; // id_usuario: chave primária gerada automaticamente pelo banco
    private String nome;       // nome: nome completo do usuário
    private String login;      // login: nome de acesso único (UNIQUE no banco)
    private String senha;      // senha: senha de acesso em texto simples
    private String perfil;     // perfil: 'ADMIN' ou 'OPERADOR' (restrito via CHECK no banco)

    // Construtor vazio — necessário para que o DAO consiga criar o objeto antes de preencher os campos.
    // Gerado com o Generator do IntelliJ (ALT + INSERT) → opção "No fields".
    public Usuario() {}

    // Getters e Setters — permitem ler e alterar os atributos de fora da classe de forma controlada.
    // Gerados com o Generator do IntelliJ (ALT + INSERT) → opção "Getter and Setter".

    public Integer getIdUsuario() { return idUsuario; }             // retorna o id do usuário
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; } // define o id

    public String getNome() { return nome; }                        // retorna o nome
    public void setNome(String nome) { this.nome = nome; }          // define o nome

    public String getLogin() { return login; }                      // retorna o login
    public void setLogin(String login) { this.login = login; }      // define o login

    public String getSenha() { return senha; }                      // retorna a senha
    public void setSenha(String senha) { this.senha = senha; }      // define a senha

    public String getPerfil() { return perfil; }                    // retorna o perfil (ADMIN/OPERADOR)
    public void setPerfil(String perfil) { this.perfil = perfil; }  // define o perfil
}
