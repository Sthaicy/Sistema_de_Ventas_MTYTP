package InventarioLogistica;

public class CONEXION {
    public static java.sql.Connection conectar() throws java.sql.SQLException {
        return integracion.ConexionSistema.conectar();
    }
}
