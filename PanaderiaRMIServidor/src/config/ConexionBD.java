package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fabrica de conexiones JDBC para SQL Server.
 *
 * Cada DAO solicita una conexion nueva y la cierra con try-with-resources. Esto
 * mantiene el servidor simple y evita compartir una conexion unica entre varias
 * llamadas RMI concurrentes.
 */
public final class ConexionBD {

    public static Connection getConnection() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private ConexionBD() {
    }

    /** Abre una conexion hacia DonAndresAPP usando el driver sqljdbc4.jar. */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("No se encontro el driver JDBC de SQL Server.", ex);
        }

        return DriverManager.getConnection(
                ServidorConfig.getJdbcUrl(),
                ServidorConfig.DB_USER,
                ServidorConfig.DB_PASSWORD
        );
    }
}
