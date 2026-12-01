package dao;

import integracion.ConexionSistema;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class ReporteDAO {
    public DefaultTableModel consultar(String tipo, String desde, String hasta, int categoria, String canal) throws SQLException {
        String filtros=" v.estado IN ('CONFIRMADA','Y') AND v.fecha_hora>=? AND v.fecha_hora<DATE_ADD(?,INTERVAL 1 DAY) AND (?='TODOS' OR v.canal=?) ";
        String sql;
        if (tipo.equals("MAS_VENDIDOS") || tipo.equals("MENOS_VENDIDOS")) {
            sql="SELECT p.codigo AS Codigo,p.nombre AS Producto,COALESCE(s.unidades,0) AS Unidades,COALESCE(s.importe,0) AS Importe "
            + "FROM productos p LEFT JOIN (SELECT d.id_producto,SUM(d.cantidad) AS unidades,SUM(d.subtotal) AS importe FROM ventas v JOIN detalle_ventas d ON d.id_venta=v.id_venta WHERE "+filtros+" GROUP BY d.id_producto) s ON s.id_producto=p.id_producto "
            + "WHERE p.activo=1 AND (?=0 OR p.id_categoria=?) ORDER BY Unidades "+(tipo.equals("MAS_VENDIDOS") ? "DESC" : "ASC")+",p.nombre";
        } else if (tipo.equals("CLIENTES")) {
            sql="SELECT c.id_cliente AS Cliente,CONCAT(c.nombre,' ',COALESCE(c.apellido,'')) AS Nombre,COUNT(DISTINCT v.id_venta) AS Compras,SUM(d.subtotal) AS Importe "
            + "FROM ventas v JOIN clientes c ON c.id_cliente=v.id_cliente JOIN detalle_ventas d ON d.id_venta=v.id_venta JOIN productos p ON p.id_producto=d.id_producto WHERE "+filtros+"AND (?=0 OR p.id_categoria=?) GROUP BY c.id_cliente,c.nombre,c.apellido ORDER BY Importe DESC";
        } else {
            String periodo="DATE(v.fecha_hora)";
            if (tipo.equals("SEMANA")) periodo="YEARWEEK(v.fecha_hora,3)";
            if (tipo.equals("MES")) periodo="DATE_FORMAT(v.fecha_hora,'%Y-%m')";
            sql="SELECT "+periodo+" AS Periodo,v.canal AS Canal,COUNT(DISTINCT v.id_venta) AS Ventas,SUM(d.cantidad) AS Unidades,SUM(d.cantidad*d.precio_unitario) AS Subtotal,SUM(d.descuento) AS Descuento,SUM(d.subtotal) AS Productos "
            + "FROM ventas v JOIN detalle_ventas d ON d.id_venta=v.id_venta JOIN productos p ON p.id_producto=d.id_producto WHERE "+filtros+" AND (?=0 OR p.id_categoria=?) GROUP BY Periodo,v.canal ORDER BY Periodo,v.canal";
        }
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setString(1,desde);
            ps.setString(2,hasta);
            ps.setString(3,canal);
            ps.setString(4,canal);
            ps.setInt(5,categoria);
            ps.setInt(6,categoria);
            try (ResultSet rs=ps.executeQuery()) {
                return tabla(rs);
            }
        }
    }
    public String resumen(String desde,String hasta,int categoria,String canal) throws SQLException {
        String sql="SELECT v.canal,SUM(d.subtotal) FROM ventas v JOIN detalle_ventas d ON d.id_venta=v.id_venta JOIN productos p ON p.id_producto=d.id_producto "
        + "WHERE v.estado IN ('CONFIRMADA','Y') AND v.fecha_hora>=? AND v.fecha_hora<DATE_ADD(?,INTERVAL 1 DAY) AND (?=0 OR p.id_categoria=?) AND (?='TODOS' OR v.canal=?) GROUP BY v.canal";
        double live=0,tienda=0;
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setString(1,desde);
            ps.setString(2,hasta);
            ps.setInt(3,categoria);
            ps.setInt(4,categoria);
            ps.setString(5,canal);
            ps.setString(6,canal);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    if (rs.getString(1).equals("LIVE")) live=rs.getDouble(2);
                    else tienda=rs.getDouble(2);
                }
            }
        }
        return String.format(java.util.Locale.US,"Productos vendidos: Live Bs %.2f   Tienda Bs %.2f   Total Bs %.2f (envío separado en comprobantes)",live,tienda,live+tienda);
    }
    public static DefaultTableModel tabla(ResultSet rs) throws SQLException {
        DefaultTableModel modelo=new DefaultTableModel() {
            @Override public boolean isCellEditable(int fila,int columna) {
                return false;
            }
        };
        int columnas=rs.getMetaData().getColumnCount();
        for (int i=1;i<=columnas;i++) modelo.addColumn(rs.getMetaData().getColumnLabel(i));
        while (rs.next()) {
            Object[] fila=new Object[columnas];
            for (int i=0;i<columnas;i++) fila[i]=rs.getObject(i+1);
            modelo.addRow(fila);
        }
        return modelo;
    }
    public DefaultTableModel comprobante(int venta) throws SQLException {
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement("SELECT p.nombre AS Producto,d.cantidad AS Cantidad,d.precio_unitario AS Precio,d.descuento AS Descuento,d.subtotal AS Total FROM detalle_ventas d JOIN productos p ON p.id_producto=d.id_producto WHERE d.id_venta=?")) {
            ps.setInt(1,venta);
            try (ResultSet rs=ps.executeQuery()) {
                return tabla(rs);
            }
        }
    }
    public String cabeceraVenta(int venta) throws SQLException {
        String sql="SELECT v.id_cliente,v.fecha_hora,v.canal,v.total,CONCAT(c.nombre,' ',COALESCE(c.apellido,'')),COALESCE(p.costo_envio,0),COALESCE(pa.numero_transaccion,'Sin registro') FROM ventas v JOIN clientes c ON c.id_cliente=v.id_cliente LEFT JOIN pedidos p ON p.id_pedido=v.id_pedido LEFT JOIN pagos pa ON pa.id_pedido=p.id_pedido WHERE v.id_venta=?";
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,venta);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("La venta no existe.");
                if (integracion.Sesion.rol.equals("CLIENTE") && integracion.Sesion.idCliente!=rs.getInt(1)) throw new SQLException("La venta pertenece a otro cliente.");
                return "Venta #"+venta+". Cliente: "+rs.getString(5)+". Fecha: "+rs.getString(2)+". Canal: "+rs.getString(3)+". Envío: Bs "+rs.getString(6)+". Total pagado: Bs "+rs.getString(4)+". Transacción: "+rs.getString(7);
            }
        }
    }
    public DefaultTableModel cierreLive(int live) throws SQLException {
        String sql="SELECT p.nombre AS Producto,SUM(d.cantidad) AS Unidades,SUM(d.descuento) AS Descuento,SUM(d.subtotal) AS Ingreso FROM ventas v JOIN detalle_ventas d ON d.id_venta=v.id_venta JOIN productos p ON p.id_producto=d.id_producto WHERE v.id_live=? AND v.estado IN ('CONFIRMADA','Y') GROUP BY p.id_producto,p.nombre ORDER BY Unidades DESC";
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,live);
            try (ResultSet rs=ps.executeQuery()) {
                return tabla(rs);
            }
        }
    }
    public String cabeceraLive(int live) throws SQLException {
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement("SELECT fecha,hora_inicio,hora_fin,estado,TIMESTAMPDIFF(MINUTE,TIMESTAMP(fecha,hora_inicio),TIMESTAMP(fecha,hora_fin)) FROM lives WHERE id_live=?")) {
            ps.setInt(1,live);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("El live no existe.");
                if (!rs.getString(4).equals("CERRADO")) throw new SQLException("El resumen de cierre requiere un live cerrado.");
                return "Live #"+live+". Fecha: "+rs.getString(1)+". Inicio: "+rs.getString(2)+". Fin: "+rs.getString(3)+". Duración: "+rs.getInt(5)+" minutos. Productos ordenados del más vendido al menos vendido.";
            }
        }
    }
}
