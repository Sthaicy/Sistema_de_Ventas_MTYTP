package integracion;

import java.sql.Connection;
import java.sql.SQLException;

public class ConexionSistema {
    public static Connection conectar() throws SQLException {
        Connection cn = dba.Mysql.getConnection();

        if (cn == null) {
            throw new SQLException("No se pudo establecer la conexión con la base de datos.");
        }

        return cn;
    }
}
