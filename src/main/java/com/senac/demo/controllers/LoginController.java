package com.senac.demo.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

// Controller da tela de login.
// Cada controller está vinculado a um arquivo .fxml e gerencia os eventos (cliques, digitação) daquela tela.
// A ligação entre o .fxml e este controller é feita pelo atributo fx:controller no arquivo FXML.
public class LoginController {

    // @FXML indica que o atributo será preenchido automaticamente pelo FXMLLoader
    // com o componente cujo fx:id no arquivo .fxml corresponde ao nome do atributo.
    @FXML
    private TextField txtUsuario; // campo de texto onde o usuário digita o login

    @FXML
    private PasswordField txtSenha; // campo de senha (exibe bolinhas no lugar das letras)

    // Chamado automaticamente pelo JavaFX logo após o FXMLLoader terminar de carregar o .fxml.
    // Usado para configurações iniciais da tela antes que o usuário interaja.
    @FXML
    public void initialize() {
        txtUsuario.requestFocus(); // coloca o cursor no campo usuário assim que a tela abre
    }

    // Método chamado quando o usuário clica no botão "Entrar".
    // A ligação com o botão é feita pelo atributo onAction="#entrar" no arquivo login.fxml.
    @FXML
    void entrar(ActionEvent event) {
        String usuario = txtUsuario.getText().trim(); // lê o texto digitado e remove espaços das bordas
        String senha   = txtSenha.getText().trim();   // lê a senha digitada e remove espaços das bordas

        // Valida se os campos foram preenchidos antes de tentar o login
        if (usuario.isEmpty() || senha.isEmpty()) {
            mostrarErro("Preencha usuário e senha.");
            return; // interrompe a execução do método para não prosseguir com campos vazios
        }

        // Autenticação simples por enquanto — substituir por DAO na aula 8
        if (usuario.equals("admin") && senha.equals("1234")) {
            abrirTelaPrincipal(event); // credenciais corretas: navega para a tela principal
        } else {
            mostrarErro("Usuário ou senha incorretos."); // exibe mensagem de erro
            txtSenha.clear();          // limpa o campo senha por segurança
            txtUsuario.requestFocus(); // volta o foco para o campo usuário
        }
    }

    // Navega da tela de login para a tela principal do sistema.
    // Reutiliza o mesmo Stage (janela), apenas troca a cena (Scene) exibida.
    private void abrirTelaPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/senac/demo/main.fxml") // carrega o layout da tela principal
            );
            Parent root = loader.load(); // constrói os componentes definidos no main.fxml

            Stage stage = (Stage) txtUsuario.getScene().getWindow(); // obtém a janela atual
            stage.setScene(new Scene(root, 900, 600)); // substitui o conteúdo da janela pela tela principal
            stage.setTitle("Sistema RH");  // atualiza o título da janela
            stage.centerOnScreen();        // centraliza a janela no monitor
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir a tela principal.\n" + e.getMessage());
        }
    }

    // Exibe um dialog de erro com a mensagem informada.
    // Alert.AlertType.ERROR usa o ícone e estilo padrão de erro do sistema operacional.
    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR); // cria um dialog de erro
        alert.setTitle("Erro");          // título da janela do dialog
        alert.setHeaderText(null);       // remove o cabeçalho (deixa só a mensagem)
        alert.setContentText(mensagem);  // define o texto exibido no dialog
        alert.showAndWait();             // exibe o dialog e aguarda o usuário fechar antes de continuar
    }
}