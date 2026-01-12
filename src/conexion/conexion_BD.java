package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion_BD {

    private static final String URL = "jdbc:mysql://localhost:3306/gestion_asistencia?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "USUARIO";
    private static final String PASS = "PASSWORD";

    public static Connection conectar() {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(URL, USER, PASS);

        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Error conectando a la BD: " + e.getMessage(), e);
        }
    }
}
