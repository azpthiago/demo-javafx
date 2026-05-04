package com.senac.demo.controllers;

import com.senac.demo.DAO.AvaliacaoDAO;
import com.senac.demo.DAO.FuncionarioDAO;
import com.senac.demo.models.Avaliacao;
import com.senac.demo.models.Funcionario;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Controller da tela de Avaliação de Desempenho.
// Permite registrar novas avaliações (1-5) e excluir as existentes.
public class AvaliacaoController {

    @FXML private ComboBox<Funcionario> cbFuncionario;
    @FXML private DatePicker            dtAvaliacao;
    @FXML private Spinner<Integer>      spnNota;
    @FXML private TextArea              txtObservacoes;
    @FXML private Label                 lblErroForm;

    @FXML private TableView<Avaliacao>            tabela;
    @FXML private TableColumn<Avaliacao, String>  colFuncionario;
    @FXML private TableColumn<Avaliacao, String>  colData;
    @FXML private TableColumn<Avaliacao, Integer> colNota;
    @FXML private TableColumn<Avaliacao, String>  colObs;
    @FXML private Label                           lblTotal;

    // initialize() é chamado automaticamente pelo FXMLLoader após injetar os @FXML.
    @FXML
    public void initialize() {
        colFuncionario.setCellValueFactory(new PropertyValueFactory<>("nomeFuncionario"));
        colData.setCellValueFactory(new PropertyValueFactory<>("dataAvaliacao"));
        colNota.setCellValueFactory(new PropertyValueFactory<>("nota"));
        colObs.setCellValueFactory(new PropertyValueFactory<>("observacoes"));

        tabela.setPlaceholder(new Label("Nenhuma avaliação registrada."));

        // SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, inicial)
        spnNota.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));
        dtAvaliacao.setValue(LocalDate.now());

        carregarFuncionarios();
        carregar();
    }

    // Salva uma nova avaliação após validar os campos obrigatórios.
    @FXML
    void registrar(ActionEvent event) {
        lblErroForm.setVisible(false);
        if (cbFuncionario.getValue() == null) { erroForm("Selecione um funcionário."); return; }
        if (dtAvaliacao.getValue()   == null) { erroForm("Informe a data da avaliação."); return; }

        Avaliacao a = new Avaliacao();
        a.setIdFuncionario(cbFuncionario.getValue().getIdFuncionario());
        a.setDataAvaliacao(dtAvaliacao.getValue());
        a.setNota(spnNota.getValue());
        a.setObservacoes(txtObservacoes.getText().trim());

        try {
            new AvaliacaoDAO().salvar(a);
            limparFormulario();
            carregar();
        } catch (SQLException e) { erroForm("Erro ao salvar: " + e.getMessage()); }
    }

    // Exclui fisicamente a avaliação selecionada após confirmação.
    @FXML
    void excluir(ActionEvent event) {
        Avaliacao sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { aviso("Selecione uma avaliação para excluir."); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Excluir avaliação de \"" + sel.getNomeFuncionario() + "\"?",
            ButtonType.YES, ButtonType.NO);
        c.setHeaderText(null);
        c.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    new AvaliacaoDAO().excluir(sel.getId());
                    carregar();
                } catch (SQLException e) { erro("Erro ao excluir: " + e.getMessage()); }
            }
        });
    }

    @FXML void limpar(ActionEvent event) { limparFormulario(); }

    private void carregar() {
        try {
            List<Avaliacao> lista = new AvaliacaoDAO().listar();
            tabela.setItems(FXCollections.observableArrayList(lista));
            lblTotal.setText(lista.size() + " avaliação(ões)");
        } catch (SQLException e) { erro("Erro ao carregar avaliações: " + e.getMessage()); }
    }

    private void carregarFuncionarios() {
        try {
            List<Funcionario> lista = new FuncionarioDAO().listar();
            cbFuncionario.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) { erro("Erro ao carregar funcionários: " + e.getMessage()); }
    }

    private void limparFormulario() {
        cbFuncionario.setValue(null);
        dtAvaliacao.setValue(LocalDate.now());
        spnNota.getValueFactory().setValue(3);
        txtObservacoes.clear();
        lblErroForm.setVisible(false);
    }

    private void erroForm(String msg) { lblErroForm.setText(msg); lblErroForm.setVisible(true); }
    private void erro(String msg)     { new Alert(Alert.AlertType.ERROR,   msg).showAndWait(); }
    private void aviso(String msg)    { new Alert(Alert.AlertType.WARNING,  msg).showAndWait(); }
}
