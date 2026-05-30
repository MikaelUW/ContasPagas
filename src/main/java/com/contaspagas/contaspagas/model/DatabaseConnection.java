package com.contaspagas.contaspagas.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gerenciador de conexão JDBC com o banco de dados MySQL.
 * Fornece conexões ativas para que o DAO execute suas operações CRUD.
 */
public class DatabaseConnection {
    // Configurações padrão de desenvolvimento local (XAMPP / MySQL local)
    private static final String URL = "jdbc:mysql://localhost:3306/payroll_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Ajustar conforme configuração local se necessário

    private DatabaseConnection() {
        // Privado para evitar instanciação
    }

    /**
     * Estabelece e retorna uma conexão ativa com o MySQL.
     * 
     * @return Connection JDBC
     * @throws SQLException se houver falha de rede, credenciais inválidas ou BD offline
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Força o carregamento do driver JDBC para garantir compatibilidade
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do MySQL não encontrado no classpath. Certifique-se de compilar via Maven.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
