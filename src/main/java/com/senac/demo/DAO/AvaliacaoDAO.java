package com.senac.demo.DAO;

import com.senac.demo.infra.ConexaoDB;
import com.senac.demo.models.Avaliacao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO responsável por todas as operações SQL da tabela "avaliacao".
public class AvaliacaoDAO {

    // Lista todas as avaliações com JOIN no funcionário para exibir o nome.
    public List<Avaliacao> listar() throws SQLException {
        String sql = """
            SELECT a.*, func.nome AS nome_funcionario
            FROM avaliacao a
            JOIN funcionario func ON a.id_funcionario = func.id_funcionario
            ORDER BY a.data_avaliacao DESC
            """;
        List<Avaliacao> lista = new ArrayList<>();
        try (Statement st = ConexaoDB.getConexao().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // INSERT de uma nova avaliação de desempenho.
    public void salvar(Avaliacao a) throws SQLException {
        String sql = """
            INSERT INTO avaliacao (id_funcionario, data_avaliacao, nota, observacoes)
            VALUES (?, ?, ?, ?)
            """;
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(sql)) {
            st.setInt(1, a.getIdFuncionario());
            st.setString(2, a.getDataAvaliacao().toString());
            st.setInt(3, a.getNota());
            st.setString(4, a.getObservacoes());
            st.executeUpdate();
        }
    }

    // Exclui uma avaliação — a exclusão aqui é física pois avaliações não vinculam outras tabelas.
    public void excluir(int id) throws SQLException {
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(
                "DELETE FROM avaliacao WHERE id_avaliacao=?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    // Converte uma linha do ResultSet em objeto Avaliacao.
    private Avaliacao mapear(ResultSet rs) throws SQLException {
        Avaliacao a = new Avaliacao();
        a.setId(rs.getInt("id_avaliacao"));
        a.setIdFuncionario(rs.getInt("id_funcionario"));
        a.setNomeFuncionario(rs.getString("nome_funcionario"));
        a.setDataAvaliacao(LocalDate.parse(rs.getString("data_avaliacao")));
        a.setNota(rs.getInt("nota"));
        a.setObservacoes(rs.getString("observacoes"));
        return a;
    }
}
