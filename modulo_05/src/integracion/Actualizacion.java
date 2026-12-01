package integracion;

import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

public class Actualizacion {
    private static Timer reloj;
    public static synchronized void iniciar() {
        if (reloj!=null) return;
        reloj=new Timer("Actualizar reservas y lives",true);
        reloj.schedule(new TimerTask() {
            @Override public void run() {
                try {
                    actualizar();
                }
                catch (Exception e) {
                    System.out.println("Actualización: "+e.getMessage());
                }
            }
        },0,30000);
    }
    public static void actualizar() throws SQLException {
        // Las consultas de disponibilidad también ignoran los plazos vencidos.
        try (Connection cn=ConexionSistema.conectar(); Statement st=cn.createStatement()) {
            st.executeUpdate("UPDATE apartados SET estado='VENCIDO' WHERE estado='ACTIVO' AND fecha_expiracion<=NOW()");
            st.executeUpdate("UPDATE lives SET estado='EN_CURSO' WHERE estado='PROGRAMADO' AND TIMESTAMP(fecha,hora_inicio)<=NOW() AND TIMESTAMP(fecha,hora_fin)>NOW()");
            st.executeUpdate("UPDATE apartados a JOIN lives l ON l.id_live=a.id_live SET a.estado='LIBERADO' WHERE a.estado='ACTIVO' AND (l.estado IN ('CERRADO','CANCELADO') OR TIMESTAMP(l.fecha,l.hora_fin)<=NOW())");
            st.executeUpdate("UPDATE lives SET estado='CERRADO' WHERE estado IN ('PROGRAMADO','EN_CURSO') AND TIMESTAMP(fecha,hora_fin)<=NOW()");
        }
    }
}
