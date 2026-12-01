package conexion;

public class Conexion {
    public static java.sql.Connection conectar() throws java.sql.SQLException {
        return integracion.ConexionSistema.conectar();
    }
}
