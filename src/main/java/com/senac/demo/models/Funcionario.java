package com.senac.demo.models;

import java.time.LocalDate;

// Model que representa um registro da tabela "funcionario".
// Modelos não têm lógica de negócio — servem apenas para transportar dados entre camadas.
// Os getters PRECISAM ser públicos: PropertyValueFactory usa reflection para chamá-los.
public class Funcionario {

    private int       idFuncionario;
    private String    nome;
    private String    cpf;
    private String    cargo;
    private double    salario;
    private LocalDate dataAdmissao;   // banco guarda como TEXT "YYYY-MM-DD"; convertemos via LocalDate.parse()
    private String    status;         // 'ATIVO' ou 'INATIVO' (restrição CHECK no banco)
    private int       idDepartamento;
    private String    nomeDepto;      // não é coluna da tabela funcionario — vem do JOIN com departamento

    public Funcionario() {}

    public int       getIdFuncionario()                 { return idFuncionario; }
    public void      setIdFuncionario(int id)           { this.idFuncionario = id; }

    public String    getNome()                          { return nome; }
    public void      setNome(String nome)               { this.nome = nome; }

    public String    getCpf()                           { return cpf; }
    public void      setCpf(String cpf)                 { this.cpf = cpf; }

    public String    getCargo()                         { return cargo; }
    public void      setCargo(String cargo)             { this.cargo = cargo; }

    public double    getSalario()                       { return salario; }
    public void      setSalario(double salario)         { this.salario = salario; }

    public LocalDate getDataAdmissao()                  { return dataAdmissao; }
    public void      setDataAdmissao(LocalDate data)    { this.dataAdmissao = data; }

    public String    getStatus()                        { return status; }
    public void      setStatus(String status)           { this.status = status; }

    public int       getIdDepartamento()                { return idDepartamento; }
    public void      setIdDepartamento(int id)          { this.idDepartamento = id; }

    public String    getNomeDepto()                     { return nomeDepto; }
    public void      setNomeDepto(String nome)          { this.nomeDepto = nome; }

    // toString() é usado no ComboBox de outras telas (ex.: seleção de funcionário nas Férias)
    @Override
    public String toString() { return nome + " (" + cpf + ")"; }
}