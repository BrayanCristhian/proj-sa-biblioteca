package com.biblioteca.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões JDBC. Lê db.properties (no classpath) e permite
 * sobrescrever com as variáveis de ambiente DB_URL, DB_USER e DB_PASS.
 */
public class ConnectionFactory {
    private static final Properties CONFIG = carregarConfig();

    private static Properties carregarConfig() {
        Properties p = new Properties();
        try (InputStream in = ConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler db.properties", e);
        }
        return p;
    }

    private static String valor(String env, String chave, String padrao) {
        String v = System.getenv(env);
        return v != null ? v : CONFIG.getProperty(chave, padrao);
    }

    public static Connection getConnection() {
        String url = valor("DB_URL", "db.url", "jdbc:mysql://localhost:3306/DB_BIBLIOTECA");
        String user = valor("DB_USER", "db.user", "root");
        String pass = valor("DB_PASS", "db.pass", "");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver do MySQL não encontrado no classpath", e);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados: " + e.getMessage(), e);
        }
    }
}
