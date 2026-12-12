//Este package contiene todos los parámetros para acceder a Oracle.
package cl.duoc.modalidades.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // conexion a oracle
    private static final String URL = "jdbc:oracle:thin:@192.168.56.1:1521/XEPDB1";
    private static final String USUARIO = "SYSTEM";
    private static final String CLAVE = "Informatica.26#";

    // Constructor privado
    private ConexionBD() {
    }

    // Obtener conexión a la base de datos
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
