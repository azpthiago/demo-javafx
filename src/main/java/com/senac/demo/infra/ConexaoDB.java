package com.senac.demo.infra;

import java.sql.*;

// Classe de infraestrutura responsável pela conexão com o banco de dados SQLite.
// Segue o padrão Singleton: garante que apenas UMA conexão existe durante toda a execução.
public class ConexaoDB {

    // URL de conexão JDBC. "sistemarh.db" é o arquivo do banco criado na raiz do projeto.
    private static final String URL = "jdbc:sqlite:sistemarh.db";

    // Única instância da conexão compartilhada por toda a aplicação
    private static Connection conexao;

    // Construtor privado — impede que outras classes instanciem esta classe diretamente
    private ConexaoDB() {}

    // Função responsável por gerar uma nova conexão quando chamada dentro do sistema.
    // Caso já tenha sido criada uma, ele irá retornar ela mesma para ser utilizada
    // seguindo o padrão do Singleton.
    public static Connection getConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) { // só cria nova conexão se necessário
            conexao = DriverManager.getConnection(URL); // abre o arquivo .db (cria se não existir)
            try (Statement st = conexao.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON"); // ativa checagem de chaves estrangeiras no SQLite
            }
        }
        return conexao; // retorna a conexão pronta para uso
    }

    // Função responsável por inicializar o banco de dados criando tabelas
    // e adicionando registros base dentro delas.
    public static void inicializar() throws SQLException {
        Connection conn = getConexao(); // obtém (ou cria) a conexão
        criarTabelas(conn);             // executa os CREATE TABLE
        inserirDadosInicias(conn);      // insere usuário admin e departamentos padrão
    }

    // Função de criar tabelas dentro do banco de dados através de SQL base.
    // "CREATE TABLE IF NOT EXISTS" evita erro caso a tabela já exista.
    private static void criarTabelas(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) { // try-with-resources fecha o Statement automaticamente

            // Tabela que armazena os usuários com acesso ao sistema (login/senha)
            st.execute("""
                CREATE TABLE IF NOT EXISTS usuario(
                    id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome       TEXT NOT NULL,
                    login      TEXT NOT NULL UNIQUE,
                    senha      TEXT NOT NULL,
                    perfil     TEXT NOT NULL DEFAULT 'OPERADOR' CHECK(perfil IN ('ADMIN','OPERADOR'))
                )
            """);

            // Tabela que armazena os departamentos da empresa
            st.execute("""
                CREATE TABLE IF NOT EXISTS departamento(
                    id_departamento INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome            TEXT NOT NULL UNIQUE,
                    descricao       TEXT
                )
            """);

            // Tabela de funcionários — adicionada na Aula 14.
            // id_departamento é chave estrangeira: o PRAGMA foreign_keys garante a integridade.
            st.execute("""
                CREATE TABLE IF NOT EXISTS funcionario(
                    id_funcionario  INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome            TEXT    NOT NULL,
                    cpf             TEXT    NOT NULL UNIQUE,
                    cargo           TEXT    NOT NULL,
                    salario         REAL    DEFAULT 0,
                    data_admissao   TEXT    NOT NULL,
                    status          TEXT    NOT NULL DEFAULT 'ATIVO'
                                    CHECK(status IN ('ATIVO','INATIVO')),
                    id_departamento INTEGER REFERENCES departamento(id_departamento)
                )
            """);

            // Tabela de férias — adicionada na Aula 15.
            // status controla o ciclo: AGENDADO → APROVADO ou CANCELADO.
            st.execute("""
                CREATE TABLE IF NOT EXISTS ferias(
                    id_ferias      INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_funcionario INTEGER NOT NULL REFERENCES funcionario(id_funcionario),
                    data_inicio    TEXT    NOT NULL,
                    data_fim       TEXT    NOT NULL,
                    dias_totais    INTEGER NOT NULL,
                    status         TEXT    NOT NULL DEFAULT 'AGENDADO'
                                   CHECK(status IN ('AGENDADO','APROVADO','CONCLUIDO','CANCELADO'))
                )
            """);

            // Tabela de avaliações de desempenho — adicionada na Aula 15.
            // nota é inteiro de 1 a 5 (CHECK garante a restrição no banco).
            st.execute("""
                CREATE TABLE IF NOT EXISTS avaliacao(
                    id_avaliacao   INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_funcionario INTEGER NOT NULL REFERENCES funcionario(id_funcionario),
                    data_avaliacao TEXT    NOT NULL,
                    nota           INTEGER NOT NULL CHECK(nota BETWEEN 1 AND 5),
                    observacoes    TEXT
                )
            """);
        }
    }

    // Função para inserir dados base na aplicação, necessária para gerar login de administrador.
    // "INSERT OR IGNORE" pula o INSERT silenciosamente se o registro já existir (evita duplicatas).
    private static void inserirDadosInicias(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {

            // Cria o usuário administrador padrão (login: admin | senha: 1234)
            st.execute("INSERT OR IGNORE INTO usuario (nome,login,senha,perfil) VALUES ('Administrador','admin','1234','ADMIN')");

            // Insere os quatro departamentos padrão da empresa
            st.execute("INSERT OR IGNORE INTO departamento (nome,descricao) VALUES ('Tecnologia da Informação','Desenvolvimento e infraestrutura')");
            st.execute("INSERT OR IGNORE INTO departamento (nome,descricao) VALUES ('Recursos Humanos','Gestão de pessoas')");
            st.execute("INSERT OR IGNORE INTO departamento (nome,descricao) VALUES ('Financeiro','Controladoria e finanças')");
            st.execute("INSERT OR IGNORE INTO departamento (nome,descricao) VALUES ('Operações','Processos operacionais')");

            // Funcionários de exemplo — só insere se a tabela ainda estiver vazia
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM funcionario");
            if (rs.next() && rs.getInt(1) == 0) {
                st.execute("INSERT INTO funcionario (nome,cpf,cargo,salario,data_admissao,status,id_departamento) VALUES ('Ana Souza','11111111111','Analista de Sistemas',5800.00,'2023-03-01','ATIVO',1)");
                st.execute("INSERT INTO funcionario (nome,cpf,cargo,salario,data_admissao,status,id_departamento) VALUES ('Carlos Lima','22222222222','Desenvolvedor Java',6500.00,'2022-07-15','ATIVO',1)");
                st.execute("INSERT INTO funcionario (nome,cpf,cargo,salario,data_admissao,status,id_departamento) VALUES ('Maria Costa','33333333333','Analista de RH',4200.00,'2021-11-01','ATIVO',2)");
                st.execute("INSERT INTO funcionario (nome,cpf,cargo,salario,data_admissao,status,id_departamento) VALUES ('João Pereira','44444444444','Contador',5100.00,'2020-05-20','ATIVO',3)");
            }
        }
    }

    // Função para fechar conexão com o banco de dados.
    // Utilizada principalmente na hora de sair da aplicação (chamada em App.stop()).
    public static void fechar() {
        try {
            if (conexao != null && !conexao.isClosed()) conexao.close(); // fecha apenas se estiver aberta
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}