package com.senac.demo.models;

import java.time.LocalDate;

// Model que representa um registro da tabela "ferias".
// nomeFuncionario vem de JOIN com a tabela funcionario — não é coluna da tabela ferias.
public class Ferias {

    private int       id;
    private int       idFuncionario;
    private String    nomeFuncionario; // alias do JOIN, não coluna de ferias
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private int       diasTotais;
    private String    status;

    public Ferias() {}

    public int       getId()                           { return id; }
    public void      setId(int id)                     { this.id = id; }

    public int       getIdFuncionario()                { return idFuncionario; }
    public void      setIdFuncionario(int id)          { this.idFuncionario = id; }

    public String    getNomeFuncionario()               { return nomeFuncionario; }
    public void      setNomeFuncionario(String nome)    { this.nomeFuncionario = nome; }

    public LocalDate getDataInicio()                    { return dataInicio; }
    public void      setDataInicio(LocalDate d)         { this.dataInicio = d; }

    public LocalDate getDataFim()                       { return dataFim; }
    public void      setDataFim(LocalDate d)            { this.dataFim = d; }

    public int       getDiasTotais()                    { return diasTotais; }
    public void      setDiasTotais(int dias)            { this.diasTotais = dias; }

    public String    getStatus()                        { return status; }
    public void      setStatus(String status)           { this.status = status; }
}
