package com.senac.demo.controllers;

import com.senac.demo.DAO.UsuarioDAO;
import com.senac.demo.models.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

// Controller da tela de login.
// Substituímos a autenticação hardcoded pela consulta real ao banco via UsuarioDAO.
public class LoginController {

    // @FXML indica que o atributo será preenchido automaticamente pelo FXMLLoader
    // com o componente cujo fx:id no arquivo .fxml corresponde ao nome do atributo.
    @FXML
    private TextField txtUsuario; // campo de texto onde o usuário digita o login

    @FXML
    private PasswordField txtSenha; // campo de senha (exibe bolinhas no lugar das letras)

    @FXML
    private Label lblErro; // label de erro: inicialmente invisível

    @FXML
    private Button btnEntrar; // referência necessária para obter o Stage ao navegar

    // Chamado automaticamente pelo JavaFX logo após o FXMLLoader terminar de carregar o .fxml.
    @FXML
    public void initialize() {
        lblErro.setVisible(false);
        txtUsuario.requestFocus();
        txtSenha.setOnAction(this::entrar); // Enter no campo senha dispara o login
    }

    // Método chamado quando o usuário clica no botão "Entrar" (ou pressiona Enter na senha).
    @FXML
    void entrar(ActionEvent event) {
        lblErro.setVisible(false);
        String usuario = txtUsuario.getText().trim();
        String senha   = txtSenha.getText().trim();

        if (usuario.isEmpty() || senha.isEmpty()) {
            mostrarErro("Preencha usuário e senha.");
            return;
        }

        try {
            // UsuarioDAO consulta o banco com PreparedStatement — evita SQL Injection
            // Retorna o objeto Usuario se encontrar, ou null se as credenciais forem inválidas
            Usuario logado = new UsuarioDAO().autenticar(usuario, senha);

            if (logado == null) {
                mostrarErro("Usuário ou senha incorretos.");
                txtSenha.clear();
                txtUsuario.requestFocus();
                return;
            }

            abrirTelaPrincipal(logado.getNome()); // passa o nome para o cabeçalho da tela principal

        } catch (SQLException e) {
            mostrarErro("Erro de banco: " + e.getMessage());
        }
    }

    // Navega da tela de login para a tela principal do sistema.
    // Reutiliza o mesmo Stage (janela), apenas troca a cena (Scene) exibida.
    private void abrirTelaPrincipal(String nomeUsuario) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/senac/demo/main.fxml"));
            Parent root = loader.load();

            // Obtém o controller da tela principal para passar o nome do usuário logado
            MainController ctrl = loader.getController();
            ctrl.setUsuario(nomeUsuario);

            Stage stage = (Stage) btnEntrar.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 650));
            stage.setTitle("Sistema RH");
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (IOException e) {
            mostrarErro("Erro ao abrir tela principal: " + e.getMessage());
        }
    }

    // Exibe a mensagem de erro no label abaixo dos campos.
    private void mostrarErro(String msg) {
        lblErro.setText(msg);
        lblErro.setVisible(true);
    }
}