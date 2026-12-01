package Admin;

public class FrmAuditoria extends javax.swing.JFrame {

    public FrmAuditoria() { initComponents(); setLocationRelativeTo(null); actualizarActionPerformed(null); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Bitácora de solo lectura. Últimas 500 acciones.");
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        btnActualizar = new javax.swing.JButton();
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::actualizarActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("FrmAuditoria");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTitulo,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(scrolltabla,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnActualizar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnVolver,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE)).addGap(12)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
                .addComponent(lblTitulo,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(scrolltabla,javax.swing.GroupLayout.PREFERRED_SIZE,180,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnActualizar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnVolver,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addGap(4)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void actualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_actualizarActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.Statement ps=cn.createStatement(); java.sql.ResultSet rs=ps.executeQuery("SELECT a.fecha_hora,u.nombre_usuario,a.accion,a.tabla_afectada,a.id_registro,a.descripcion FROM auditoria a JOIN usuarios u ON u.id_usuario=a.id_usuario ORDER BY a.id_auditoria DESC LIMIT 500")) { tabla.setModel(dao.ReporteDAO.tabla(rs)); }
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_actualizarActionPerformed
    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
