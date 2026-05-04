package com.senac.demo.DAO;

import com.senac.demo.infra.ConexaoDB;
import com.senac.demo.models.Ferias;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO responsável por todas as operações SQL da tabela "ferias".
public class FeriasDAO {

    // Lista todos os registros de férias com JOIN no funcionário para exibir o nome.
    public List<Ferias> listar() throws SQLException {
        String sql = """
            SELECT f.*, func.nome AS nome_funcionario
            FROM ferias f
            JOIN funcionario func ON f.id_funcionario = func.id_funcionario
            ORDER BY f.data_inicio DESC
            """;
        List<Ferias> lista = new ArrayList<>();
        try (Statement st = ConexaoDB.getConexao().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // INSERT de um novo agendamento de férias.
    public void salvar(Ferias f) throws SQLException {
        String sql = """
            INSERT INTO ferias (id_funcionario, data_inicio, data_fim, dias_totais, status)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(sql)) {
            st.setInt(1, f.getIdFuncionario());
            st.setString(2, f.getDataInicio().toString());
            st.setString(3, f.getDataFim().toString());
            st.setInt(4, f.getDiasTotais());
            st.setString(5, f.getStatus());
            st.executeUpdate();
        }
    }

    // Atualiza apenas o status (AGENDADO → APROVADO ou CANCELADO).
    public void atualizarStatus(int id, String status) throws SQLException {
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(
                "UPDATE ferias SET status=? WHERE id_ferias=?")) {
            st.setString(1, status);
            st.setInt(2, id);
            st.executeUpdate();
        }
    }

    // Converte uma linha do ResultSet em objeto Ferias.
    private Ferias mapear(ResultSet rs) throws SQLException {
        Ferias f = new Ferias();
        f.setId(rs.getInt("id_ferias"));
        f.setIdFuncionario(rs.getInt("id_funcionario"));
        f.setNomeFuncionario(rs.getString("nome_funcionario"));
        f.setDataInicio(LocalDate.parse(rs.getString("data_inicio")));
        f.setDataFim(LocalDate.parse(rs.getString("data_fim")));
        f.setDiasTotais(rs.getInt("dias_totais"));
        f.setStatus(rs.getString("status"));
        return f;
    }
}
