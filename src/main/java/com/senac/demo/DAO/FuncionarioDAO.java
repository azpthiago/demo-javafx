package com.senac.demo.DAO;

import com.senac.demo.infra.ConexaoDB;
import com.senac.demo.models.Funcionario;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO responsável por todas as operações SQL da tabela "funcionario".
// Concentra o SQL aqui para manter os controllers livres de código de banco.
public class FuncionarioDAO {

    // Lista apenas funcionários ATIVOS com JOIN no departamento para obter o nome do depto.
    public List<Funcionario> listar() throws SQLException {
        String sql = """
            SELECT f.*, d.nome AS nome_depto
            FROM funcionario f
            LEFT JOIN departamento d ON f.id_departamento = d.id_departamento
            WHERE f.status = 'ATIVO'
            ORDER BY f.nome
            """;
        try (Statement st = ConexaoDB.getConexao().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapearLista(rs);
        }
    }

    // Filtra funcionários por departamento e/ou status — usado pelo módulo de Relatórios.
    // Parâmetros null indicam "sem filtro" para aquela dimensão.
    public List<Funcionario> filtrar(Integer idDepartamento, String status) throws SQLException {
        StringBuilder sb = new StringBuilder("""
            SELECT f.*, d.nome AS nome_depto
            FROM funcionario f
            LEFT JOIN departamento d ON f.id_departamento = d.id_departamento
            WHERE 1=1
            """);
        if (idDepartamento != null) sb.append(" AND f.id_departamento = ").append(idDepartamento);
        if (status  != null)        sb.append(" AND f.status = '").append(status).append("'");
        sb.append(" ORDER BY f.nome");
        try (Statement st = ConexaoDB.getConexao().createStatement();
             ResultSet rs = st.executeQuery(sb.toString())) {
            return mapearLista(rs);
        }
    }

    // Busca por nome, CPF ou cargo usando LIKE — os três "?" recebem o mesmo valor com "%termo%".
    public List<Funcionario> buscar(String termo) throws SQLException {
        String sql = """
            SELECT f.*, d.nome AS nome_depto
            FROM funcionario f
            LEFT JOIN departamento d ON f.id_departamento = d.id_departamento
            WHERE f.status = 'ATIVO'
              AND (f.nome LIKE ? OR f.cpf LIKE ? OR f.cargo LIKE ?)
            ORDER BY f.nome
            """;
        String p = "%" + termo + "%";
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(sql)) {
            st.setString(1, p);
            st.setString(2, p);
            st.setString(3, p);
            return mapearLista(st.executeQuery());
        }
    }

    // INSERT — usado ao salvar um novo funcionário no formulário.
    // PreparedStatement com "?" previne SQL Injection.
    public void salvar(Funcionario f) throws SQLException {
        String sql = """
            INSERT INTO funcionario (nome,cpf,cargo,salario,data_admissao,status,id_departamento)
            VALUES (?,?,?,?,?,?,?)
            """;
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(sql)) {
            st.setString(1, f.getNome());
            st.setString(2, f.getCpf());
            st.setString(3, f.getCargo());
            st.setDouble(4, f.getSalario());
            st.setString(5, f.getDataAdmissao().toString()); // LocalDate → "YYYY-MM-DD"
            st.setString(6, f.getStatus());
            st.setInt(7, f.getIdDepartamento());
            st.executeUpdate();
        }
    }

    // UPDATE — usado ao salvar as alterações de um funcionário existente.
    public void atualizar(Funcionario f) throws SQLException {
        String sql = """
            UPDATE funcionario
            SET nome=?, cpf=?, cargo=?, salario=?, data_admissao=?, status=?, id_departamento=?
            WHERE id_funcionario=?
            """;
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(sql)) {
            st.setString(1, f.getNome());
            st.setString(2, f.getCpf());
            st.setString(3, f.getCargo());
            st.setDouble(4, f.getSalario());
            st.setString(5, f.getDataAdmissao().toString());
            st.setString(6, f.getStatus());
            st.setInt(7, f.getIdDepartamento());
            st.setInt(8, f.getIdFuncionario());
            st.executeUpdate();
        }
    }

    // Inativação lógica — nunca DELETE!
    // Registros inativados ainda aparecem no histórico de férias e avaliações.
    public void inativar(int id) throws SQLException {
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(
                "UPDATE funcionario SET status='INATIVO' WHERE id_funcionario=?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    // ---- helpers privados ----

    private List<Funcionario> mapearLista(ResultSet rs) throws SQLException {
        List<Funcionario> lista = new ArrayList<>();
        while (rs.next()) lista.add(mapear(rs));
        return lista;
    }

    // Converte uma linha do ResultSet em um objeto Funcionario.
    private Funcionario mapear(ResultSet rs) throws SQLException {
        Funcionario f = new Funcionario();
        f.setIdFuncionario(rs.getInt("id_funcionario"));
        f.setNome(rs.getString("nome"));
        f.setCpf(rs.getString("cpf"));
        f.setCargo(rs.getString("cargo"));
        f.setSalario(rs.getDouble("salario"));
        f.setDataAdmissao(LocalDate.parse(rs.getString("data_admissao"))); // "YYYY-MM-DD" → LocalDate
        f.setStatus(rs.getString("status"));
        f.setIdDepartamento(rs.getInt("id_departamento"));
        f.setNomeDepto(rs.getString("nome_depto")); // alias do JOIN
        return f;
    }
}