package cl.fullsports.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {

    private static final String URL = System.getenv().getOrDefault(
            "FULLSPORT_DB_URL",
            "jdbc:mysql://localhost:3306/fullsport?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");

    private static final String USER = System.getenv().getOrDefault("FULLSPORT_DB_USER", "root");

    private static final String PASSWORD = System.getenv().getOrDefault("FULLSPORT_DB_PASSWORD", "root");

    private Conexion() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Cierra una conexión abierta. Los DAO usan try-with-resources, que la cierra
    // automáticamente; este método sirve si se abre una conexión fuera de ese bloque.
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
