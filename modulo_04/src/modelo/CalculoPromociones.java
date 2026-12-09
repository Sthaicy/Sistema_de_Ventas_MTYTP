package modelo;

import java.sql.*;
import java.util.ArrayList;

public class CalculoPromociones {
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
    public static double porcentaje(double base, double valor) {
        return redondear(base * valor / 100);
    }
    public static double fijo(double base, double valor) {
        return redondear(Math.min(base, Math.max(0, valor)));
    }
    public static double dosPorUno(int cantidad, double precio) {
        return redondear((cantidad / 2) * precio);
    }
    public static double combo(double base, double precio, int grupos) {
        return redondear(Math.max(0, base - precio * grupos));
    }
    public ResultadoCompra calcular(Connection cn, ArrayList<LineaCompra> lineas, int cliente,
    Integer live, String codigo, double envio) throws SQLException {
        ResultadoCompra resultado = new ResultadoCompra();
        for (LineaCompra linea : lineas) {
            linea.descuento = 0;
            resultado.subtotal += linea.importe();
        }
        resultado.subtotal = redondear(resultado.subtotal);
        resultado.envio = redondear(envio);
        int promocionCupon = 0;
        if (codigo != null && !codigo.trim().isEmpty()) {
            String sql = "SELECT * FROM cupones WHERE codigo = ? AND activo=1 "
            + "AND (fecha_inicio IS NULL OR fecha_inicio<=NOW()) AND (fecha_fin IS NULL OR fecha_fin>=NOW()) FOR UPDATE";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("El cupón no existe o está vencido.");
                    resultado.idCupon = rs.getInt("id_cupon");
                    promocionCupon = rs.getInt("id_promocion");
                    if (resultado.subtotal < rs.getDouble("monto_minimo")) throw new SQLException("La compra no alcanza el mínimo del cupón.");
                    if (rs.getObject("limite_global") != null && rs.getInt("usos_actuales") >= rs.getInt("limite_global")) throw new SQLException("El cupón agotó sus usos.");
                    int limite = rs.getInt("limite_por_cliente");
                    if (rs.getObject("limite_por_cliente") != null && usosCliente(cn, resultado.idCupon, cliente) >= limite)
                    throw new SQLException("El cliente ya alcanzó el límite del cupón.");
                }
            }
        }
        // Primero el cupón solicitado; sin cupón se elige la automática de mayor prioridad.
        String sql = "SELECT id_promocion FROM promociones WHERE activo=1 AND NOW() BETWEEN fecha_inicio AND fecha_fin "
        + "AND (id_live IS NULL OR id_live=?) AND COALESCE(monto_minimo,0)<=? "
        + "AND ((?=0 AND modo_aplicacion='AUTOMATICA') OR id_promocion=?) ORDER BY prioridad DESC,id_promocion";
        ArrayList<Integer> candidatas = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (live == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, live);
            ps.setDouble(2, resultado.subtotal);
            ps.setInt(3, promocionCupon);
            ps.setInt(4, promocionCupon);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) candidatas.add(rs.getInt(1));
            }
        }
        ordenarReglas(cn, candidatas);
        for (int id : candidatas) {
            double[] descuentos = descuentoPromocion(cn, id, lineas);
            double suma = 0;
            for (double descuento : descuentos) suma += descuento;
            if (suma > 0) {
                for (int i=0; i<lineas.size(); i++) lineas.get(i).descuento = descuentos[i];
                resultado.descuento = redondear(suma);
                try (PreparedStatement ps = cn.prepareStatement("SELECT nombre FROM promociones WHERE id_promocion=?")) {
                    ps.setInt(1,id);
                    try (ResultSet rs=ps.executeQuery()) {
                        rs.next();
                        resultado.promocion=rs.getString(1);
                    }
                }
                break;
            }
        }
        if (promocionCupon > 0 && resultado.descuento == 0) throw new SQLException("El cupón no corresponde a estos productos, cantidades o live.");
        resultado.total = redondear(resultado.subtotal - resultado.descuento + resultado.envio);
        return resultado;
    }
    private int usosCliente(Connection cn, int cupon, int cliente) throws SQLException {
        try (PreparedStatement ps=cn.prepareStatement("SELECT COUNT(*) FROM uso_cupones WHERE id_cupon=? AND id_cliente=?")) {
            ps.setInt(1,cupon);
            ps.setInt(2,cliente);
            try (ResultSet rs=ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    private void ordenarReglas(Connection cn, ArrayList<Integer> ids) throws SQLException {
        // PRIORIDAD indica que id_promocion debe ir antes que id_promocion_relacionada.
        try (PreparedStatement ps=cn.prepareStatement("SELECT id_promocion,id_promocion_relacionada FROM reglas_promocion WHERE tipo_regla='PRIORIDAD' ORDER BY id_regla"); ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                int primero=ids.indexOf(rs.getInt(1)), segundo=ids.indexOf(rs.getInt(2));
                if (primero>=0 && segundo>=0 && primero>segundo) {
                    Integer id=ids.remove(primero);
                    ids.add(segundo,id);
                }
            }
        }
        // EXCLUSION queda respetada porque nunca se acumulan promociones en una compra.
    }
    private double[] descuentoPromocion(Connection cn, int id, ArrayList<LineaCompra> lineas) throws SQLException {
        double[] descuentos = new double[lineas.size()];
        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM promociones WHERE id_promocion=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String tipo = rs.getString("tipo");
                String alcance = rs.getString("alcance");
                double valor = rs.getDouble("valor");
                if (tipo.equals("COMBO")) return descuentoCombo(cn, id, lineas, rs.getDouble("precio_combo"));

                // Cargar una sola vez los productos o categorías de la promoción.
                ArrayList<Integer> elementos = new ArrayList<>();
                if (!alcance.equals("COMPRA")) {
                    String sql = alcance.equals("PRODUCTO")
                            ? "SELECT id_producto FROM promocion_productos WHERE id_promocion=?"
                            : "SELECT id_categoria FROM promocion_categorias WHERE id_promocion=?";
                    try (PreparedStatement relacion = cn.prepareStatement(sql)) {
                        relacion.setInt(1, id);
                        try (ResultSet filas = relacion.executeQuery()) {
                            while (filas.next()) elementos.add(filas.getInt(1));
                        }
                    }
                }
                double[] bases = new double[lineas.size()];
                double base = 0;
                for (int i = 0; i < lineas.size(); i++) {
                    LineaCompra linea = lineas.get(i);
                    int elemento = alcance.equals("PRODUCTO") ? linea.idProducto : linea.idCategoria;
                    if (alcance.equals("COMPRA") || elementos.contains(elemento)) {
                        bases[i] = linea.importe();
                        base += bases[i];
                        if (tipo.equals("DOS_POR_UNO")) descuentos[i] = dosPorUno(linea.cantidad, linea.precio);
                    }
                }
                if (tipo.equals("DOS_POR_UNO")) return descuentos;
                double total = tipo.equals("PORCENTAJE")
                        ? porcentaje(base, Math.min(100, Math.max(0, valor))) : fijo(base, valor);
                return repartir(bases, total);
            }
        }
    }
    private double[] descuentoCombo(Connection cn,int id,ArrayList<LineaCompra> lineas,double precioCombo) throws SQLException {
        double[] descuentos=new double[lineas.size()];
        int[] necesarias=new int[lineas.size()];
        int grupos=Integer.MAX_VALUE, elementos=0;
        try (PreparedStatement ps=cn.prepareStatement("SELECT id_producto,cantidad_requerida FROM promocion_productos WHERE id_promocion=?")) {
            ps.setInt(1,id);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    elementos++;
                    boolean encontrado=false;
                    int requerida=rs.getInt(2);
                    if (requerida<=0) return descuentos;
                    for (int i=0;i<lineas.size();i++) if (lineas.get(i).idProducto==rs.getInt(1)) {
                        necesarias[i]=requerida;
                        grupos=Math.min(grupos,lineas.get(i).cantidad/requerida);
                        encontrado=true;
                    }
                    if (!encontrado) return descuentos;
                }
            }
        }
        if (elementos==0 || grupos==0) return descuentos;
        double base = 0;
        double[] bases = new double[lineas.size()];
        for (int i = 0; i < lineas.size(); i++) {
            bases[i] = necesarias[i] * grupos * lineas.get(i).precio;
            base += bases[i];
        }
        return repartir(bases, combo(base, precioCombo, grupos));
    }
    // La misma distribución sirve para porcentajes, descuentos fijos y combos.
    private double[] repartir(double[] bases, double total) {
        double[] descuentos = new double[bases.length];
        double base = 0;
        int ultimo = -1;
        for (int i = 0; i < bases.length; i++) {
            base += bases[i];
            if (bases[i] > 0) ultimo = i;
        }
        double pendiente = total;
        for (int i = 0; i < bases.length; i++) if (bases[i] > 0) {
            descuentos[i] = i == ultimo ? redondear(pendiente)
                    : Math.min(redondear(pendiente), redondear(total * bases[i] / base));
            pendiente = redondear(pendiente - descuentos[i]);
        }
        return descuentos;
    }
    public void registrarUso(Connection cn, ResultadoCompra resultado, int cliente, int venta) throws SQLException {
        if (resultado.idCupon==0) return;
        try (PreparedStatement ps=cn.prepareStatement("INSERT INTO uso_cupones(id_cupon,id_cliente,id_venta) VALUES (?,?,?)")) {
            ps.setInt(1,resultado.idCupon);
            ps.setInt(2,cliente);
            ps.setInt(3,venta);
            ps.executeUpdate();
        }
        try (PreparedStatement ps=cn.prepareStatement("UPDATE cupones SET usos_actuales=usos_actuales+1 WHERE id_cupon=?")) {
            ps.setInt(1,resultado.idCupon);
            ps.executeUpdate();
        }
    }
}
