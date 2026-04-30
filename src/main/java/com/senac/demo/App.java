package com.senac.demo;

// Imports principais utilizados.
import com.senac.demo.infra.ConexaoDB;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Classe principal da aplicação JavaFX.
// Extende Application — obrigação do JavaFX para que o framework gerencie o ciclo de vida da janela.
// O JavaFX chama os métodos start() e stop() automaticamente nos momentos corretos.
public class App extends Application {

    // Método chamado automaticamente pelo JavaFX após sua inicialização.
    // Recebe o Stage (janela principal) já criado pelo framework.
    // "throws Exception" permite que erros de banco ou carregamento de FXML se propaguem.
    @Override
    public void start(Stage stage) throws Exception {
        ConexaoDB.inicializar(); // inicia o banco de dados: cria tabelas e insere dados padrão

        // Busca a tela de login dentro da pasta resource.
        // FXMLLoader.load() lê o arquivo .fxml e constrói os componentes visuais descritos nele.
        Parent root = FXMLLoader.load(getClass().getResource("/com/senac/demo/login.fxml"));

        // Inicia a tela de login com todas as definições que selecionamos
        stage.setTitle("Sistema RH");              // coloca o título na barra da janela
        stage.setScene(new Scene(root, 420, 460)); // define tamanho: largura 420px e altura 460px
        stage.setResizable(false);                 // trava a tela para não ser reajustada pelo usuário
        stage.centerOnScreen();                    // centraliza a tela criada no meio do monitor
        stage.show();                              // exibe a janela na tela
    }

    // Método chamado automaticamente pelo JavaFX quando o usuário fecha a janela.
    // Ideal para liberar recursos como conexões com banco de dados.
    @Override
    public void stop() {
        ConexaoDB.fechar(); // ao sair do app, fecha a conexão com o banco de dados
    }

    // Ponto de entrada da aplicação Java.
    // launch() inicializa o JavaFX internamente e chama start() em seguida.
    public static void main(String[] args) {
        launch(args); // função que inicia a aplicação geral
    }
}