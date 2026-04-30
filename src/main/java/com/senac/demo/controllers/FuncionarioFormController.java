package com.senac.demo.controllers;

import com.senac.demo.DAO.DepartamentoDAO;
import com.senac.demo.DAO.FuncionarioDAO;
import com.senac.demo.models.Departamento;
import com.senac.demo.models.Funcionario;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

// Controller do formulário de cadastro/edição de funcionário.
// Recebe o funcionário via setFuncionario(): null = novo, objeto = edição.
public class FuncionarioFormController {

    @FXML private Label                  lblTitulo;
    @FXML private TextField              txtNome;
    @FXML private TextField              txtCpf;
    @FXML private TextField              txtCargo;
    @FXML private TextField              txtSalario;
    @FXML private DatePicker             dtAdmissao;
    @FXML private ComboBox<Departamento> cbDepto;
    @FXML private RadioButton            rbAtivo;
    @FXML private RadioButton            rbInativo;
    @FXML private Label                  lblErro;

    private Funcionario edicao; // null = modo novo, objeto = modo edição

    @FXML
    public void initialize() {
        lblErro.setVisible(false);
        rbAtivo.setSelected(true);
        carregarDepartamentos(); // popula o ComboBox antes de o formulário aparecer
    }

    // Chamado pelo FuncionarioListaController antes de showAndWait().
    // Técnica de passagem de estado: null sinaliza "novo", objeto sinaliza "editar".
    public void setFuncionario(Funcionario f) {
        this.edicao = f;
        if (f == null) {
            lblTitulo.setText("Novo Funcionário");
            return; // campos permanecem em branco
        }
        // Preenche os campos com os dados do funcionário selecionado
        lblTitulo.setText("Editar Funcionário");
        txtNome.setText(f.getNome());
        txtCpf.setText(f.getCpf());
        txtCargo.setText(f.getCargo());
        txtSalario.setText(String.format("%.2f", f.getSalario()));
        dtAdmissao.setValue(f.getDataAdmissao());
        rbAtivo.setSelected("ATIVO".equals(f.getStatus()));
        rbInativo.setSelected("INATIVO".equals(f.getStatus()));

        // Localiza e seleciona o departamento correspondente no ComboBox via Stream
        cbDepto.getItems().stream()
            .filter(d -> d.getIdDepartamento() == f.getIdDepartamento())
            .findFirst()
            .ifPresent(cbDepto::setValue);
    }

    @FXML
    void salvar(ActionEvent event) {
        if (!validar()) return;

        Funcionario f = edicao != null ? edicao : new Funcionario();
        f.setNome(txtNome.getText().trim());
        f.setCpf(txtCpf.getText().replaceAll("\\D", "")); // remove pontos, traços, espaços
        f.setCargo(txtCargo.getText().trim());
        f.setSalario(parseSalario());
        f.setDataAdmissao(dtAdmissao.getValue());
        f.setStatus(rbAtivo.isSelected() ? "ATIVO" : "INATIVO");
        f.setIdDepartamento(cbDepto.getValue().getIdDepartamento());

        try {
            if (edicao == null) new FuncionarioDAO().salvar(f);    // INSERT
            else                new FuncionarioDAO().atualizar(f); // UPDATE
            fechar();
        } catch (SQLException e) {
            mostrarErro("Erro ao salvar: " + e.getMessage());
        }
    }

    @FXML void cancelar(ActionEvent e) { fechar(); }

    private boolean validar() {
        limparErros();
        if (txtNome.getText().isBlank())
            return campoErro(txtNome, "Nome é obrigatório.");
        String cpf = txtCpf.getText().replaceAll("\\D", "");
        if (cpf.length() != 11)
            return campoErro(txtCpf, "CPF deve ter 11 dígitos.");
        if (txtCargo.getText().isBlank())
            return campoErro(txtCargo, "Cargo é obrigatório.");
        if (dtAdmissao.getValue() == null) {
            mostrarErro("Data de admissão é obrigatória.");
            return false;
        }
        if (cbDepto.getValue() == null) {
            mostrarErro("Selecione um departamento.");
            return false;
        }
        return true;
    }

    // Destaca o campo com borda vermelha e exibe a mensagem de erro.
    private boolean campoErro(TextField campo, String msg) {
        campo.setStyle("-fx-border-color: #e53935; -fx-border-width: 1.5;");
        mostrarErro(msg);
        campo.requestFocus();
        return false;
    }

    private void mostrarErro(String msg) {
        lblErro.setText(msg);
        lblErro.setVisible(true);
    }

    private void limparErros() {
        lblErro.setVisible(false);
        txtNome.setStyle("");
        txtCpf.setStyle("");
        txtCargo.setStyle("");
    }

    private double parseSalario() {
        try { return Double.parseDouble(txtSalario.getText().replace(",", ".")); }
        catch (NumberFormatException e) { return 0; }
    }

    private void carregarDepartamentos() {
        try {
            List<Departamento> lista = new DepartamentoDAO().listar();
            cbDepto.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Erro ao carregar departamentos.").show();
        }
    }

    private void fechar() {
        ((Stage) txtNome.getScene().getWindow()).close();
    }
}