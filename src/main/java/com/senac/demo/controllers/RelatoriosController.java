package com.senac.demo.controllers;

import com.senac.demo.DAO.DepartamentoDAO;
import com.senac.demo.DAO.FuncionarioDAO;
import com.senac.demo.models.Departamento;
import com.senac.demo.models.Funcionario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Controller da tela de Relatórios.
// Permite filtrar funcionários por departamento e status, e exportar o resultado como CSV.
public class RelatoriosController {

    @FXML private ComboBox<String>       cbStatus;
    @FXML private ComboBox<Departamento> cbDepto;
    @FXML private Label                  lblResultado;

    @FXML private TableView<Funcionario>           tabela;
    @FXML private TableColumn<Funcionario, String> colNome;
    @FXML private TableColumn<Funcionario, String> colCpf;
    @FXML private TableColumn<Funcionario, String> colCargo;
    @FXML private TableColumn<Funcionario, String> colDepto;
    @FXML private TableColumn<Funcionario, String> colAdmissao;
    @FXML private TableColumn<Funcionario, String> colStatus;

    // initialize() é chamado automaticamente pelo FXMLLoader após injetar os @FXML.
    @FXML
    public void initialize() {
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colCargo.setCellValueFactory(new PropertyValueFactory<>("cargo"));
        colDepto.setCellValueFactory(new PropertyValueFactory<>("nomeDepto"));
        colAdmissao.setCellValueFactory(new PropertyValueFactory<>("dataAdmissao"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tabela.setPlaceholder(new Label("Aplique os filtros e clique em Gerar Relatório."));

        cbStatus.setItems(FXCollections.observableArrayList("TODOS", "ATIVO", "INATIVO"));
        cbStatus.setValue("ATIVO");

        carregarDepartamentos();
    }

    // Executa a consulta com os filtros selecionados e popula a tabela.
    @FXML
    void gerar(ActionEvent event) {
        try {
            // null = sem filtro de departamento; "Todos" no ComboBox também equivale a sem filtro
            Integer idDepartamento = cbDepto.getValue() != null
                && !"Todos".equals(cbDepto.getValue().getNome())
                ? cbDepto.getValue().getIdDepartamento() : null;

            String status = "TODOS".equals(cbStatus.getValue()) ? null : cbStatus.getValue();

            List<Funcionario> lista = new FuncionarioDAO().filtrar(idDepartamento, status);
            ObservableList<Funcionario> obs = FXCollections.observableArrayList(lista);
            tabela.setItems(obs);
            lblResultado.setText(lista.size() + " funcionário(s) encontrado(s)");
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Erro ao gerar relatório: " + e.getMessage()).showAndWait();
        }
    }

    // Exporta o conteúdo atual da tabela para um arquivo CSV na pasta home do usuário.
    @FXML
    void exportarCsv(ActionEvent event) {
        ObservableList<Funcionario> lista = tabela.getItems();
        if (lista.isEmpty()) { aviso("Gere o relatório antes de exportar."); return; }

        String caminho = System.getProperty("user.home") + "/relatorio_funcionarios.csv";

        try (FileWriter fw = new FileWriter(caminho)) {
            fw.write("Nome,CPF,Cargo,Departamento,Data Admissao,Status\n");
            for (Funcionario f : lista) {
                fw.write(String.format("%s,%s,%s,%s,%s,%s\n",
                    f.getNome(), f.getCpf(), f.getCargo(),
                    f.getNomeDepto() != null ? f.getNomeDepto() : "",
                    f.getDataAdmissao(), f.getStatus()));
            }
            new Alert(Alert.AlertType.INFORMATION,
                "Arquivo exportado em:\n" + caminho).showAndWait();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Erro ao exportar: " + e.getMessage()).showAndWait();
        }
    }

    // Popula o ComboBox de departamentos incluindo "Todos" como primeira opção.
    private void carregarDepartamentos() {
        try {
            List<Departamento> lista = new ArrayList<>();
            Departamento todos = new Departamento(0, "Todos");
            lista.add(todos);
            lista.addAll(new DepartamentoDAO().listar());
            cbDepto.setItems(FXCollections.observableArrayList(lista));
            cbDepto.setValue(todos);
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Erro ao carregar departamentos.").show();
        }
    }

    private void aviso(String msg) { new Alert(Alert.AlertType.WARNING, msg).showAndWait(); }
}
