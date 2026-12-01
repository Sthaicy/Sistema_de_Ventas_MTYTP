package integracion;

import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionSistema {
    public static Connection conectar() throws SQLException {
        Properties datos = new Properties();
        File archivo = new File(System.getProperty("ventas.config", "config.properties"));
        if (!archivo.exists()) archivo = new File("../config.properties");
        if (!archivo.exists()) throw new SQLException("No se encontró config.properties. Revise la guía de instalación.");
        try (FileInputStream entrada = new FileInputStream(archivo)) {
            datos.load(entrada);
        } catch (Exception e) {
            throw new SQLException("No se pudo leer config.properties", e);
        }
        String url = "jdbc:mysql://" + datos.getProperty("db.host", "localhost")
        + ":" + datos.getProperty("db.port", "3306") + "/"
        + datos.getProperty("db.nombre", "inventario_logistica")
        + "?connectTimeout=5000&socketTimeout=15000";
        return DriverManager.getConnection(url, datos.getProperty("db.usuario"), datos.getProperty("db.password", ""));
    }
}
