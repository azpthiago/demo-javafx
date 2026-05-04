package com.senac.demo.models;

import java.time.LocalDate;

// Model que representa um registro da tabela "avaliacao".
// nomeFuncionario vem de JOIN com a tabela funcionario — não é coluna da tabela avaliacao.
public class Avaliacao {

    private int       id;
    private int       idFuncionario;
    private String    nomeFuncionario; // alias do JOIN, não coluna de avaliacao
    private LocalDate dataAvaliacao;
    private int       nota;
    private String    observacoes;

    public Avaliacao() {}

    public int       getId()                           { return id; }
    public void      setId(int id)                     { this.id = id; }

    public int       getIdFuncionario()                { return idFuncionario; }
    public void      setIdFuncionario(int id)          { this.idFuncionario = id; }

    public String    getNomeFuncionario()               { return nomeFuncionario; }
    public void      setNomeFuncionario(String nome)    { this.nomeFuncionario = nome; }

    public LocalDate getDataAvaliacao()                 { return dataAvaliacao; }
    public void      setDataAvaliacao(LocalDate d)      { this.dataAvaliacao = d; }

    public int       getNota()                          { return nota; }
    public void      setNota(int nota)                  { this.nota = nota; }

    public String    getObservacoes()                   { return observacoes; }
    public void      setObservacoes(String obs)         { this.observacoes = obs; }
}
