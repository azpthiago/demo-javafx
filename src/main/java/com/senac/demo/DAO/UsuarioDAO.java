package com.senac.demo.DAO;

import com.senac.demo.infra.ConexaoDB;
import com.senac.demo.models.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Classe DAO (Data Access Object) responsável pelas operações de banco de dados da tabela "usuario".
// Concentra todo o SQL relacionado a usuários, mantendo os controllers livres de código de banco.
public class UsuarioDAO {

    // Função responsável por mapear os dados recebidos do banco de dados,
    // colocando todos os valores dentro de um objeto Usuario para retornar.
    // ResultSet é o cursor que aponta para a linha atual retornada pelo SELECT.
    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario dadosUsuario = new Usuario();               // cria um objeto vazio
        dadosUsuario.setIdUsuario(rs.getInt("id_usuario")); // lê a coluna id_usuario como inteiro
        dadosUsuario.setNome(rs.getString("nome"));         // lê a coluna nome como texto
        dadosUsuario.setLogin(rs.getString("login"));       // lê a coluna login como texto
        dadosUsuario.setPerfil(rs.getString("perfil"));     // lê a coluna perfil como texto
        dadosUsuario.setSenha(rs.getString("senha"));       // lê a coluna senha como texto
        return dadosUsuario; // retorna o objeto preenchido com os dados da linha
    }

    // Função de autenticação de usuário.
    // A autenticação é realizada através de uma busca no banco de dados pelo login e senha.
    // Retorna o objeto Usuario se encontrar, ou null se as credenciais forem inválidas.
    // Usa PreparedStatement com "?" para evitar SQL Injection — nunca concatene valores direto no SQL!
    public Usuario autenticar(String login, String senha) throws SQLException {
        String SQL = "SELECT * FROM usuario WHERE login = ? AND senha = ?"; // consulta parametrizada
        try (PreparedStatement st = ConexaoDB.getConexao().prepareStatement(SQL)) { // prepara o comando
            st.setString(1, login); // substitui o 1º "?" pelo login informado
            st.setString(2, senha); // substitui o 2º "?" pela senha informada
            ResultSet resultado = st.executeQuery(); // executa o SELECT e armazena as linhas retornadas
            if (resultado.next()) return mapear(resultado); // se encontrou registro, converte e retorna
        }
        return null; // retorna null se nenhum usuário corresponde às credenciais
    }
}