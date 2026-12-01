package vista;

public class FrmReportes extends javax.swing.JFrame {
    private dao.ReporteDAO reportes=new dao.ReporteDAO();
    private String titulo="Reporte";
    private String descripcion="";

    public FrmReportes() {
        initComponents();
        setLocationRelativeTo(null);
        txtDesde.setText(java.time.LocalDate.now().minusMonths(2).toString());
        txtHasta.setText(java.time.LocalDate.now().toString());
        try (java.sql.Connection cn=integracion.ConexionSistema.conectar();
             java.sql.PreparedStatement ps=cn.prepareStatement("SELECT id_categoria,nombre FROM categorias WHERE activo=1"); java.sql.ResultSet rs=ps.executeQuery()) {
            while (rs.next()) cmbCategoria.addItem(rs.getInt(1)+" - "+rs.getString(2));
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblFiltros = new javax.swing.JLabel();
        lblFiltros.setText("Fechas AAAA-MM-DD. Categoría y canal se aplican a todas las consultas.");
        txtDesde = new javax.swing.JTextField();
        txtDesde.setToolTipText("Fecha inicial AAAA-MM-DD");
        txtDesde.setText("");
        txtHasta = new javax.swing.JTextField();
        txtHasta.setToolTipText("Fecha final AAAA-MM-DD");
        txtHasta.setText("");
        cmbCategoria = new javax.swing.JComboBox<>();
        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"0 - Todas las categorías"}));
        cmbCanal = new javax.swing.JComboBox<>();
        cmbCanal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"TODOS","LIVE","TIENDA"}));
        cmbTipo = new javax.swing.JComboBox<>();
        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"DIA","SEMANA","MES","MAS_VENDIDOS","MENOS_VENDIDOS","CLIENTES"}));
        btnConsultar = new javax.swing.JButton();
        btnConsultar.setText("Consultar");
        btnConsultar.addActionListener(this::consultarActionPerformed);
        lblResumen = new javax.swing.JLabel();
        lblResumen.setText("Totales por canal");
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        btnExportar = new javax.swing.JButton();
        btnExportar.setText("Guardar reporte HTML para imprimir o PDF");
        btnExportar.addActionListener(this::exportarActionPerformed);
        txtNumero = new javax.swing.JTextField();
        txtNumero.setToolTipText("Número de venta o live");
        txtNumero.setText("");
        btnVenta = new javax.swing.JButton();
        btnVenta.setText("Comprobante del número de venta indicado");
        btnVenta.addActionListener(this::ventaActionPerformed);
        btnLive = new javax.swing.JButton();
        btnLive.setText("Resumen del número de live indicado");
        btnLive.addActionListener(this::liveActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("FrmReportes");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblFiltros,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(txtDesde,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(txtHasta,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(cmbCategoria,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(cmbCanal,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(cmbTipo,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnConsultar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(lblResumen,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(scrolltabla,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnExportar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(txtNumero,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnVenta,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnLive,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnVolver,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE)).addGap(12)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
                .addComponent(lblFiltros,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(txtDesde,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(txtHasta,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(cmbCategoria,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(cmbCanal,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(cmbTipo,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnConsultar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(lblResumen,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(scrolltabla,javax.swing.GroupLayout.PREFERRED_SIZE,180,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnExportar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(txtNumero,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnVenta,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnLive,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnVolver,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addGap(4)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void consultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_consultarActionPerformed
        try {
            integracion.Sesion.exigir("COMERCIAL","ADMINISTRADOR");
            java.time.LocalDate desde=java.time.LocalDate.parse(txtDesde.getText().trim());
            java.time.LocalDate hasta=java.time.LocalDate.parse(txtHasta.getText().trim());
            if (desde.isAfter(hasta)) throw new Exception("La fecha inicial debe ser anterior a la final.");
            int categoria=Integer.parseInt(cmbCategoria.getSelectedItem().toString().split(" - ")[0]);
            String canal=cmbCanal.getSelectedItem().toString();
            tabla.setModel(reportes.consultar(cmbTipo.getSelectedItem().toString(),desde.toString(),hasta.toString(),categoria,canal));
            titulo="Reporte "+cmbTipo.getSelectedItem();
            descripcion="Desde "+desde+" hasta "+hasta+". Categoría: "+cmbCategoria.getSelectedItem()+". Canal: "+canal+". "+reportes.resumen(desde.toString(),hasta.toString(),categoria,canal);
            lblResumen.setText(reportes.resumen(desde.toString(),hasta.toString(),categoria,canal));
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_consultarActionPerformed

    private void exportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportarActionPerformed
        try {
            integracion.Sesion.exigir("COMERCIAL","ADMINISTRADOR");
            if (tabla.getColumnCount()==0) throw new Exception("Primero consulte un reporte.");
            javax.swing.JFileChooser elegir=new javax.swing.JFileChooser();
            elegir.setSelectedFile(new java.io.File("reporte.html"));
            if (elegir.showSaveDialog(this)!=javax.swing.JFileChooser.APPROVE_OPTION) return;
            java.io.File archivo=elegir.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".html")) archivo=new java.io.File(archivo.getPath()+".html");
            if (archivo.exists() && javax.swing.JOptionPane.showConfirmDialog(this,"¿Reemplazar el archivo?","Guardar",javax.swing.JOptionPane.YES_NO_OPTION)!=javax.swing.JOptionPane.YES_OPTION) return;
            dao.DocumentoHTML.guardar(archivo,titulo,descripcion,tabla.getModel());
            javax.swing.JOptionPane.showMessageDialog(this,"Documento guardado en "+archivo.getAbsolutePath());
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_exportarActionPerformed

    private void ventaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ventaActionPerformed
        try {
            integracion.Sesion.exigir("COMERCIAL","ADMINISTRADOR");
            int numero=Integer.parseInt(txtNumero.getText().trim());
            descripcion=reportes.cabeceraVenta(numero); tabla.setModel(reportes.comprobante(numero)); titulo="Comprobante de venta "+numero; lblResumen.setText("Comprobante "+numero+" listo para guardar");
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_ventaActionPerformed

    private void liveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_liveActionPerformed
        try {
            integracion.Sesion.exigir("COMERCIAL","ADMINISTRADOR");
            int numero=Integer.parseInt(txtNumero.getText().trim());
            descripcion=reportes.cabeceraLive(numero); tabla.setModel(reportes.cierreLive(numero)); titulo="Cierre de live "+numero;
            int unidades=0; double ingreso=0;
            for (int i=0;i<tabla.getRowCount();i++) { unidades+=((Number)tabla.getValueAt(i,1)).intValue(); ingreso+=((Number)tabla.getValueAt(i,3)).doubleValue(); }
            descripcion+=" Unidades vendidas: "+unidades+". Ingreso total Bs "+modelo.CalculoPromociones.redondear(ingreso)+".";
            lblResumen.setText("Cierre: "+unidades+" unidades. Ingreso Bs "+modelo.CalculoPromociones.redondear(ingreso));
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_liveActionPerformed

    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblFiltros;
    private javax.swing.JTextField txtDesde;
    private javax.swing.JTextField txtHasta;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JComboBox<String> cmbCanal;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JButton btnConsultar;
    private javax.swing.JLabel lblResumen;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JButton btnExportar;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JButton btnVenta;
    private javax.swing.JButton btnLive;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
