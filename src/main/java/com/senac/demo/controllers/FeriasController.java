package com.senac.demo.controllers;

import com.senac.demo.DAO.FeriasDAO;
import com.senac.demo.DAO.FuncionarioDAO;
import com.senac.demo.models.Ferias;
import com.senac.demo.models.Funcionario;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Controller da tela de Férias.
// Permite registrar, aprovar e cancelar agendamentos de férias.
public class FeriasController {

    @FXML private ComboBox<Funcionario> cbFuncionario;
    @FXML private DatePicker            dtInicio;
    @FXML private DatePicker            dtFim;
    @FXML private Label                 lblDias;
    @FXML private Label                 lblErroForm;

    @FXML private TableView<Ferias>            tabela;
    @FXML private TableColumn<Ferias, String>  colFuncionario;
    @FXML private TableColumn<Ferias, String>  colInicio;
    @FXML private TableColumn<Ferias, String>  colFim;
    @FXML private TableColumn<Ferias, Integer> colDias;
    @FXML private TableColumn<Ferias, String>  colStatus;
    @FXML private Label                        lblTotal;

    // initialize() é chamado automaticamente pelo FXMLLoader após injetar os @FXML.
    @FXML
    public void initialize() {
        colFuncionario.setCellValueFactory(new PropertyValueFactory<>("nomeFuncionario"));
        colInicio.setCellValueFactory(new PropertyValueFactory<>("dataInicio"));
        colFim.setCellValueFactory(new PropertyValueFactory<>("dataFim"));
        colDias.setCellValueFactory(new PropertyValueFactory<>("diasTotais"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tabela.setPlaceholder(new Label("Nenhum registro de férias encontrado."));

        // Listener: recalcula dias sempre que o usuário altera uma das datas.
        dtInicio.valueProperty().addListener((obs, old, val) -> calcularDias());
        dtFim.valueProperty().addListener((obs, old, val) -> calcularDias());

        carregarFuncionarios();
        carregar();
    }

    // Salva um novo agendamento após validar os campos do formulário.
    @FXML
    void registrar(ActionEvent event) {
        lblErroForm.setVisible(false);
        if (cbFuncionario.getValue() == null)    { erroForm("Selecione um funcionário."); return; }
        if (dtInicio.getValue() == null)          { erroForm("Informe a data de início."); return; }
        if (dtFim.getValue()    == null)          { erroForm("Informe a data de fim."); return; }
        if (!dtFim.getValue().isAfter(dtInicio.getValue())) {
            erroForm("A data de fim deve ser posterior à data de início."); return;
        }

        Ferias f = new Ferias();
        f.setIdFuncionario(cbFuncionario.getValue().getIdFuncionario());
        f.setDataInicio(dtInicio.getValue());
        f.setDataFim(dtFim.getValue());
        f.setDiasTotais((int) ChronoUnit.DAYS.between(dtInicio.getValue(), dtFim.getValue()));
        f.setStatus("AGENDADO");

        try {
            new FeriasDAO().salvar(f);
            limparFormulario();
            carregar();
        } catch (SQLException e) { erroForm("Erro ao salvar: " + e.getMessage()); }
    }

    // Altera o status do registro selecionado para APROVADO.
    @FXML
    void aprovar(ActionEvent event) { alterarStatus("APROVADO"); }

    // Altera o status do registro selecionado para CANCELADO.
    @FXML
    void cancelar(ActionEvent event) { alterarStatus("CANCELADO"); }

    @FXML
    void limpar(ActionEvent event) { limparFormulario(); }

    // Exibe diálogo de confirmação antes de alterar o status.
    private void alterarStatus(String novoStatus) {
        Ferias sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { aviso("Selecione um registro na tabela."); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Alterar status para \"" + novoStatus + "\"?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText(null);
        c.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    new FeriasDAO().atualizarStatus(sel.getId(), novoStatus);
                    carregar();
                } catch (SQLException e) { erro("Erro: " + e.getMessage()); }
            }
        });
    }

    private void carregar() {
        try {
            List<Ferias> lista = new FeriasDAO().listar();
            tabela.setItems(FXCollections.observableArrayList(lista));
            lblTotal.setText(lista.size() + " registro(s)");
        } catch (SQLException e) { erro("Erro ao carregar férias: " + e.getMessage()); }
    }

    private void carregarFuncionarios() {
        try {
            List<Funcionario> lista = new FuncionarioDAO().listar();
            cbFuncionario.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) { erro("Erro ao carregar funcionários: " + e.getMessage()); }
    }

    // Calcula a diferença em dias entre as datas e exibe no lblDias.
    private void calcularDias() {
        LocalDate ini = dtInicio.getValue();
        LocalDate fim = dtFim.getValue();
        if (ini != null && fim != null && fim.isAfter(ini)) {
            lblDias.setText(ChronoUnit.DAYS.between(ini, fim) + " dias");
        } else {
            lblDias.setText("—");
        }
    }

    private void limparFormulario() {
        cbFuncionario.setValue(null);
        dtInicio.setValue(null);
        dtFim.setValue(null);
        lblDias.setText("—");
        lblErroForm.setVisible(false);
    }

    private void erroForm(String msg) { lblErroForm.setText(msg); lblErroForm.setVisible(true); }
    private void erro(String msg)     { new Alert(Alert.AlertType.ERROR,   msg).showAndWait(); }
    private void aviso(String msg)    { new Alert(Alert.AlertType.WARNING,  msg).showAndWait(); }
}
