package cl.duoc.modalidades.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // conexion a oracle
    private static final String URL = "jdbc:oracle:thin:@Deivi-PC:1522:xe";
    private static final String USUARIO = "SYSTEM";
    private static final String CLAVE = "carito0404";

    // Constructor privado
    private ConexionBD() {
    }

    // Obtener conexión a la base de datos
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}