package com.senac.demo.DAO;

import com.senac.demo.infra.ConexaoDB;
import com.senac.demo.models.Departamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO de leitura para a tabela "departamento".
// Por enquanto só precisa listar — o cadastro de departamentos não faz parte deste módulo.
public class DepartamentoDAO {

    // Retorna todos os departamentos ordenados por nome.
    // Usado para popular o ComboBox no formulário de funcionário.
    public List<Departamento> listar() throws SQLException {
        String sql = "SELECT id_departamento, nome, descricao FROM departamento ORDER BY nome";
        List<Departamento> lista = new ArrayList<>();
        try (Statement st = ConexaoDB.getConexao().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Departamento d = new Departamento();
                d.setIdDepartamento(rs.getInt("id_departamento"));
                d.setNome(rs.getString("nome"));
                d.setDescricao(rs.getString("descricao"));
                lista.add(d);
            }
        }
        return lista;
    }
}