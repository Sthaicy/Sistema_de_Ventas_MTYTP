package dao;

import integracion.ConexionSistema;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class ReporteDAO {
    private IntegracionDAO integracionDAO = new IntegracionDAO();

    public DefaultTableModel consultar(String tipo, String desde, String hasta, int categoria, String canal) throws SQLException {
        Date inicio=Date.valueOf(desde), fin=Date.valueOf(hasta);
        if (tipo.equals("MAS_VENDIDOS") || tipo.equals("MENOS_VENDIDOS")) {
            return tabla(integracionDAO.productosVendidos(inicio,fin,categoria,canal,tipo.equals("MENOS_VENDIDOS"),0),
                    new int[]{1,2,3,4},new String[]{"Codigo","Producto","Unidades","Importe"});
        }
        if (!tipo.equals("CLIENTES")) {
            return tabla(integracionDAO.ventasPorPeriodo(inicio,fin,categoria,canal,tipo,0),
                    new int[]{0,1,2,3,4,5,6},new String[]{"Periodo","Canal","Ventas","Unidades","Subtotal","Descuento","Productos"});
        }
        String sql="SELECT c.id_cliente AS Cliente,CONCAT(c.nombre,' ',COALESCE(c.apellido,'')) AS Nombre,COUNT(DISTINCT v.id_venta) AS Compras,SUM(d.subtotal) AS Importe "
            + "FROM ventas v JOIN clientes c ON c.id_cliente=v.id_cliente JOIN detalle_ventas d ON d.id_venta=v.id_venta JOIN productos p ON p.id_producto=d.id_producto "
            + "WHERE v.estado IN ('CONFIRMADA','Y') AND v.fecha_hora>=? AND v.fecha_hora<DATE_ADD(?,INTERVAL 1 DAY) AND (?='TODOS' OR v.canal=?) "
            + "AND (?=0 OR p.id_categoria=?) GROUP BY c.id_cliente,c.nombre,c.apellido ORDER BY Importe DESC";
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setDate(1,inicio);
            ps.setDate(2,fin);
            ps.setString(3,canal);
            ps.setString(4,canal);
            ps.setInt(5,categoria);
            ps.setInt(6,categoria);
            try (ResultSet rs=ps.executeQuery()) { return tabla(rs); }
        }
    }
    public String resumen(String desde,String hasta,int categoria,String canal) throws SQLException {
        double live=0,tienda=0;
        for (Object[] fila : integracionDAO.ventasPorPeriodo(Date.valueOf(desde),Date.valueOf(hasta),categoria,canal,"TOTAL",0)) {
            if (fila[1].equals("LIVE")) live=((Number)fila[6]).doubleValue();
            else tienda=((Number)fila[6]).doubleValue();
        }
        return String.format(java.util.Locale.US,"Live: Bs %.2f   Tienda: Bs %.2f   Total productos: Bs %.2f",live,tienda,live+tienda);
    }
    private DefaultTableModel tabla(java.util.ArrayList<Object[]> filas,int[] indices,String[] columnas) {
        DefaultTableModel modelo=new DefaultTableModel(columnas,0) {
            @Override public boolean isCellEditable(int fila,int columna) { return false; }
        };
        for (Object[] datos : filas) {
            Object[] fila=new Object[indices.length];
            for (int i=0;i<indices.length;i++) fila[i]=datos[indices[i]];
            modelo.addRow(fila);
        }
        return modelo;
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
        String sql="SELECT v.id_cliente,v.fecha_hora,v.total,CONCAT(c.nombre,' ',COALESCE(c.apellido,'')) FROM ventas v JOIN clientes c ON c.id_cliente=v.id_cliente WHERE v.id_venta=?";
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,venta);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("La venta no existe.");
                if (integracion.Sesion.rol.equals("CLIENTE") && integracion.Sesion.idCliente!=rs.getInt(1)) throw new SQLException("La venta pertenece a otro cliente.");
                return "Venta #"+venta+". Cliente: "+rs.getString(4)+". Fecha: "+rs.getString(2)+". Total: Bs "+rs.getString(3);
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
        try (Connection cn=ConexionSistema.conectar(); PreparedStatement ps=cn.prepareStatement("SELECT fecha,estado FROM lives WHERE id_live=?")) {
            ps.setInt(1,live);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("El live no existe.");
                if (!rs.getString(2).equals("CERRADO")) throw new SQLException("El resumen de cierre requiere un live cerrado.");
                return "Live #"+live+". Fecha: "+rs.getString(1)+".";
            }
        }
    }
}
