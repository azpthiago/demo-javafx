package com.senac.demo.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

// Controller da tela principal do sistema.
// Gerencia a navegação pelo menu lateral e a área de conteúdo central.
public class MainController {

    @FXML
    private Label lblUsuario; // label no cabeçalho que exibirá o nome do usuário logado

    @FXML
    private Label lblStatus; // barra de status na parte inferior da tela

    @FXML
    private AnchorPane painelCentral; // painel central onde as sub-telas serão carregadas futuramente

    // Chamado quando o usuário clica em "Funcionários" no menu lateral.
    // Por enquanto apenas atualiza a barra de status (sub-tela será implementada nas próximas aulas).
    @FXML
    void abrirFuncionarios(ActionEvent event) {
        lblStatus.setText("Funcionários"); // indica na barra de status qual seção está ativa
    }

    // Chamado quando o usuário clica em "Férias" no menu lateral.
    @FXML
    void abrirFerias(ActionEvent event) {
        lblStatus.setText("Férias");
    }

    // Chamado quando o usuário clica em "Avaliações" no menu lateral.
    @FXML
    void abrirAvaliacao(ActionEvent event) {
        lblStatus.setText("Avaliações");
    }

    // Chamado quando o usuário clica em "Relatórios" no menu lateral.
    @FXML
    void abrirRelatorios(ActionEvent event) {
        lblStatus.setText("Relatórios");
    }

    // Chamado quando o usuário clica em "Sair".
    // Volta para a tela de login reutilizando a mesma janela (Stage).
    @FXML
    void sair(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/senac/demo/login.fxml") // carrega o layout da tela de login
            );
            Parent root = loader.load(); // constrói os componentes do login.fxml

            Stage stage = (Stage) lblStatus.getScene().getWindow(); // obtém a janela atual
            stage.setScene(new Scene(root, 420, 460)); // substitui o conteúdo pela tela de login
            stage.setTitle("Sistema RH - Login"); // atualiza o título da janela
            stage.setResizable(false);            // trava o redimensionamento novamente
            stage.centerOnScreen();               // centraliza a janela
        } catch (IOException e) {
            lblStatus.setText("Erro ao sair: " + e.getMessage()); // exibe o erro na barra de status
        }
    }
}