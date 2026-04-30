package com.senac.demo.models;

// Model que representa um registro da tabela "departamento".
// toString() retorna só o nome — é o texto exibido automaticamente no ComboBox da tela de formulário.
public class Departamento {

    private int    idDepartamento;
    private String nome;
    private String descricao;

    public Departamento() {}

    public int    getIdDepartamento()              { return idDepartamento; }
    public void   setIdDepartamento(int id)        { this.idDepartamento = id; }

    public String getNome()                        { return nome; }
    public void   setNome(String nome)             { this.nome = nome; }

    public String getDescricao()                   { return descricao; }
    public void   setDescricao(String descricao)   { this.descricao = descricao; }

    // JavaFX chama toString() para exibir o objeto dentro de um ComboBox ou ListView
    @Override
    public String toString() { return nome; }
}