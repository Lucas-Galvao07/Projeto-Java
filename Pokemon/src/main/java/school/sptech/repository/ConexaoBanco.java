package school.sptech.repository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoBanco {
    private static final Properties props = new Properties();
    
    static {
        try (InputStream is = ConexaoBanco.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new RuntimeException("Arquivo db.properties não encontrado em resources.");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar db.properties", e);
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
        );
    }
}