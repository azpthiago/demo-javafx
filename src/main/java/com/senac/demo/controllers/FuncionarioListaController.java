package com.senac.demo.controllers;

import com.senac.demo.DAO.FuncionarioDAO;
import com.senac.demo.models.Funcionario;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

// Controller da tela de listagem de funcionários.
// Responsável por: configurar colunas, carregar dados, abrir formulário e inativar.
public class FuncionarioListaController {

    @FXML private TableView<Funcionario>           tabela;
    @FXML private TableColumn<Funcionario, String> colNome;
    @FXML private TableColumn<Funcionario, String> colCpf;
    @FXML private TableColumn<Funcionario, String> colCargo;
    @FXML private TableColumn<Funcionario, String> colDepto;
    @FXML private TableColumn<Funcionario, String> colStatus;
    @FXML private TextField                        txtBusca;
    @FXML private Label                            lblTotal;

    @FXML
    public void initialize() {
        // PropertyValueFactory usa reflection para chamar o getter do Model.
        // "nome" → getNome(), "nomeDepto" → getNomeDepto(), etc. O getter PRECISA ser público!
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colCargo.setCellValueFactory(new PropertyValueFactory<>("cargo"));
        colDepto.setCellValueFactory(new PropertyValueFactory<>("nomeDepto")); // vem do JOIN
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tabela.setPlaceholder(new Label("Nenhum funcionário encontrado."));
        carregar();
    }

    @FXML void novo(ActionEvent e)    { abrirFormulario(null); }

    @FXML
    void editar(ActionEvent e) {
        Funcionario sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { aviso("Selecione um funcionário para editar."); return; }
        abrirFormulario(sel);
    }

    @FXML
    void inativar(ActionEvent e) {
        Funcionario sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { aviso("Selecione um funcionário para inativar."); return; }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
            "Inativar \"" + sel.getNome() + "\"?", ButtonType.YES, ButtonType.NO);
        confirmacao.setHeaderText(null);
        confirmacao.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    new FuncionarioDAO().inativar(sel.getIdFuncionario());
                    carregar(); // recarrega a tabela após a inativação
                } catch (SQLException ex) { erro("Erro ao inativar: " + ex.getMessage()); }
            }
        });
    }

    @FXML
    void buscar(ActionEvent e) {
        String termo = txtBusca.getText().trim();
        try {
            List<Funcionario> lista = termo.isEmpty()
                ? new FuncionarioDAO().listar()
                : new FuncionarioDAO().buscar(termo);
            tabela.setItems(FXCollections.observableArrayList(lista));
            lblTotal.setText(lista.size() + " funcionário(s)");
        } catch (SQLException ex) { erro("Erro na busca: " + ex.getMessage()); }
    }

    @FXML
    void limparBusca(ActionEvent e) {
        txtBusca.clear();
        carregar();
    }

    private void carregar() {
        try {
            List<Funcionario> lista = new FuncionarioDAO().listar();
            // ObservableList notifica a TableView automaticamente quando a lista muda
            tabela.setItems(FXCollections.observableArrayList(lista));
            lblTotal.setText(lista.size() + " funcionário(s) ativo(s)");
        } catch (SQLException ex) { erro("Erro ao carregar: " + ex.getMessage()); }
    }

    private void abrirFormulario(Funcionario funcionario) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/senac/demo/funcionario-form.fxml"));
            Parent root = loader.load();

            FuncionarioFormController ctrl = loader.getController();
            ctrl.setFuncionario(funcionario); // null = novo cadastro, objeto = edição

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL); // bloqueia a janela de lista enquanto o form está aberto
            stage.setScene(new Scene(root, 480, 440));
            stage.setTitle(funcionario == null ? "Novo Funcionário" : "Editar Funcionário");
            stage.setResizable(false);
            stage.showAndWait(); // aguarda o formulário fechar antes de continuar
            carregar();          // recarrega após fechar o formulário
        } catch (IOException ex) { erro("Erro ao abrir formulário: " + ex.getMessage()); }
    }

    private void erro(String msg)  { new Alert(Alert.AlertType.ERROR,   msg).showAndWait(); }
    private void aviso(String msg) { new Alert(Alert.AlertType.WARNING,  msg).showAndWait(); }
}