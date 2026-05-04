package com.senac.demo.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

// Controller da tela principal do sistema.
// Gerencia a navegação pelo menu lateral e carrega sub-telas no painelCentral.
public class MainController {

    @FXML
    private Label lblUsuario; // cabeçalho: exibe o nome do usuário logado

    @FXML
    private Label lblStatus; // barra de status na parte inferior da tela

    @FXML
    private AnchorPane painelCentral; // área central onde as sub-telas são carregadas

    // Chamado pelo LoginController logo após o login, antes de exibir a janela.
    public void setUsuario(String nome) {
        lblUsuario.setText("Olá, " + nome);
    }

    // Chamado quando o usuário clica em "Funcionários" no menu lateral.
    // Carrega a tela de listagem de funcionários no painelCentral.
    @FXML
    void abrirFuncionarios(ActionEvent event) {
        carregarPainel("/com/senac/demo/funcionario-lista.fxml", "Funcionários");
    }

    // Carrega a tela de registro de férias no painelCentral.
    @FXML
    void abrirFerias(ActionEvent event) {
        carregarPainel("/com/senac/demo/ferias.fxml", "Férias");
    }

    // Carrega a tela de avaliação de desempenho no painelCentral.
    @FXML
    void abrirAvaliacao(ActionEvent event) {
        carregarPainel("/com/senac/demo/avaliacao.fxml", "Avaliações");
    }

    // Carrega a tela de relatórios no painelCentral.
    @FXML
    void abrirRelatorios(ActionEvent event) {
        carregarPainel("/com/senac/demo/relatorios.fxml", "Relatórios");
    }

    // Chamado quando o usuário clica em "Sair".
    // Volta para a tela de login reutilizando a mesma janela (Stage).
    @FXML
    void sair(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/senac/demo/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) lblStatus.getScene().getWindow();
            stage.setScene(new Scene(root, 420, 460));
            stage.setTitle("Sistema RH - Login");
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            lblStatus.setText("Erro ao sair: " + e.getMessage());
        }
    }

    // Carrega um arquivo FXML dentro do painelCentral substituindo o conteúdo anterior.
    // As âncoras 0/0/0/0 fazem o conteúdo carregado preencher todo o AnchorPane.
    private void carregarPainel(String fxmlPath, String titulo) {
        try {
            Node conteudo = FXMLLoader.load(getClass().getResource(fxmlPath));
            AnchorPane.setTopAnchor(conteudo, 0.0);
            AnchorPane.setBottomAnchor(conteudo, 0.0);
            AnchorPane.setLeftAnchor(conteudo, 0.0);
            AnchorPane.setRightAnchor(conteudo, 0.0);
            painelCentral.getChildren().setAll(conteudo); // substitui o conteúdo anterior
            lblStatus.setText(titulo);
        } catch (IOException e) {
            lblStatus.setText("Erro ao carregar " + titulo + ": " + e.getMessage());
        }
    }
}