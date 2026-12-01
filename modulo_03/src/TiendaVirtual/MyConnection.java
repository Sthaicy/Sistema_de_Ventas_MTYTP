package TiendaVirtual;

public class MyConnection {
    public static java.sql.Connection getConnection() {
        try {
            return integracion.ConexionSistema.conectar();
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}
