package TiendaVirtual;

public class FrmPedidos extends javax.swing.JFrame {

    public FrmPedidos() { initComponents(); setLocationRelativeTo(null); actualizarActionPerformed(null); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Pedidos de tienda y lives. Seleccione una fila para avanzar o cancelar.");
        btnActualizar = new javax.swing.JButton();
        btnActualizar.setText("Actualizar pedidos");
        btnActualizar.addActionListener(this::actualizarActionPerformed);
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        lblRetiro = new javax.swing.JLabel();
        lblRetiro.setText("Para registrar el retiro: nombre y CI de quien recoge.");
        txtNombre = new javax.swing.JTextField();
        txtNombre.setToolTipText("Nombre de la persona que retira");
        txtNombre.setText("");
        txtCI = new javax.swing.JTextField();
        txtCI.setToolTipText("CI de la persona que retira");
        txtCI.setText("");
        btnAvanzar = new javax.swing.JButton();
        btnAvanzar.setText("Avanzar al siguiente estado");
        btnAvanzar.addActionListener(this::avanzarActionPerformed);
        btnCancelar = new javax.swing.JButton();
        btnCancelar.setText("Cancelar pedido y devolver stock");
        btnCancelar.addActionListener(this::cancelarActionPerformed);
        btnHistorial = new javax.swing.JButton();
        btnHistorial.setText("Ver historial de estados");
        btnHistorial.addActionListener(this::historialActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("FrmPedidos");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTitulo,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnActualizar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(scrolltabla,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(lblRetiro,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(txtNombre,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(txtCI,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnAvanzar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnCancelar,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnHistorial,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE).addComponent(btnVolver,javax.swing.GroupLayout.DEFAULT_SIZE,760,Short.MAX_VALUE)).addGap(12)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(12)
                .addComponent(lblTitulo,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnActualizar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(scrolltabla,javax.swing.GroupLayout.PREFERRED_SIZE,180,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(lblRetiro,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(txtNombre,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(txtCI,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnAvanzar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnCancelar,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnHistorial,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addComponent(btnVolver,javax.swing.GroupLayout.PREFERRED_SIZE,24,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(6).addGap(4)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private int seleccionado() throws Exception {
        int fila=tabla.getSelectedRow(); if (fila<0) throw new Exception("Seleccione un pedido.");
        return ((Number)tabla.getValueAt(fila,0)).intValue();
    }
    private void actualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_actualizarActionPerformed
        try { tabla.setModel(integracion.ServicioPedidos.listar()); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_actualizarActionPerformed
    private void avanzarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_avanzarActionPerformed
        try { integracion.ServicioPedidos.cambiar(seleccionado(),false,txtNombre.getText().trim(),txtCI.getText().trim()); actualizarActionPerformed(null); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_avanzarActionPerformed
    private void cancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarActionPerformed
        try {
            int pedido=seleccionado();
            if (javax.swing.JOptionPane.showConfirmDialog(this,"¿Cancelar el pedido y reponer sus productos?","Cancelar",javax.swing.JOptionPane.YES_NO_OPTION)!=javax.swing.JOptionPane.YES_OPTION) return;
            integracion.ServicioPedidos.cambiar(pedido,true,"",""); actualizarActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_cancelarActionPerformed
    private void historialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_historialActionPerformed
        try { javax.swing.JTable estados=new javax.swing.JTable(integracion.ServicioPedidos.historial(seleccionado())); javax.swing.JOptionPane.showMessageDialog(this,new javax.swing.JScrollPane(estados),"Historial",javax.swing.JOptionPane.INFORMATION_MESSAGE); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_historialActionPerformed
    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JLabel lblRetiro;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtCI;
    private javax.swing.JButton btnAvanzar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
