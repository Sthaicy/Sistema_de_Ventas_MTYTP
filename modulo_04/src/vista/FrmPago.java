package vista;

public class FrmPago extends javax.swing.JDialog {
    public boolean confirmado;
    private java.util.ArrayList<modelo.LineaCompra> lineas;
    private int cliente;
    private Integer live;
    private double envio;
    private String cuponCalculado="";
    private modelo.ResultadoCompra resultado;

    public FrmPago(java.awt.Frame padre, java.util.ArrayList<modelo.LineaCompra> lineas,
            int cliente, Integer live, double envio) {
        super(padre, true);
        this.lineas=lineas; this.cliente=cliente; this.live=live; this.envio=envio;
        initComponents();
        txtTransaccion.setText("SIM-"+System.currentTimeMillis());
        setLocationRelativeTo(padre);
        calcularActionPerformed(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblCupon = new javax.swing.JLabel("Cupón (opcional):");
        lblMetodo = new javax.swing.JLabel("Método de pago:");
        lblTransaccion = new javax.swing.JLabel("N.º transacción:");
        lblAyuda = new javax.swing.JLabel();
        lblAyuda.setText("Pago simulado. Cupón opcional; pulse Calcular antes de confirmar.");
        txtCupon = new javax.swing.JTextField();
        txtCupon.setToolTipText("Código de cupón opcional");
        txtCupon.setText("");
        btnCalcular = new javax.swing.JButton();
        btnCalcular.setText("Calcular descuentos");
        btnCalcular.addActionListener(this::calcularActionPerformed);
        lblTotal = new javax.swing.JLabel();
        lblTotal.setText("Subtotal / descuento / envío / total");
        cmbMetodo = new javax.swing.JComboBox<>();
        cmbMetodo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"TRANSFERENCIA_SIMULADA","EFECTIVO_SIMULADO","QR_SIMULADO"}));
        txtTransaccion = new javax.swing.JTextField();
        txtTransaccion.setToolTipText("Número de transacción de pago simulado");
        txtTransaccion.setText("");
        lblMonto = new javax.swing.JLabel();
        lblMonto.setText("Monto pagado en Bs");
        txtMonto = new javax.swing.JTextField();
        txtMonto.setToolTipText("Monto pagado en Bs");
        txtMonto.setText("");
        btnConfirmar = new javax.swing.JButton();
        btnConfirmar.setText("Confirmar pago");
        btnConfirmar.addActionListener(this::confirmarActionPerformed);
        btnCancelar = new javax.swing.JButton();
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::cancelarActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Confirmar pago");
        lblAyuda.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtCupon.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnCalcular.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cmbMetodo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtTransaccion.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblMonto.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtMonto.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnConfirmar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblCupon.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblMetodo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblTransaccion.setFont(new java.awt.Font("Segoe UI", 0, 14));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblAyuda, 0, 660, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCupon, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(txtCupon, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotal, 0, 660, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(cmbMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTransaccion, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(txtTransaccion, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addComponent(lblAyuda, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCupon, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCupon, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTransaccion, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTransaccion, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGap(8)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void calcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_calcularActionPerformed
        confirmado=false;
        try (java.sql.Connection cn=integracion.ConexionSistema.conectar()) {
            cn.setAutoCommit(false);
            try {
                resultado=new modelo.CalculoPromociones().calcular(cn,lineas,cliente,live,txtCupon.getText(),envio);
                lblTotal.setText(String.format(java.util.Locale.US,"<html>Subtotal Bs %.2f · Descuento Bs %.2f · Envío Bs %.2f<br>Total Bs %.2f<br>%s</html>",resultado.subtotal,resultado.descuento,resultado.envio,resultado.total,resultado.promocion));
                txtMonto.setText(String.format(java.util.Locale.US,"%.2f",resultado.total));
                cuponCalculado=txtCupon.getText().trim();
            } finally { cn.rollback(); }
        } catch (Exception e) {
            resultado=null;
            javax.swing.JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }//GEN-LAST:event_calcularActionPerformed

    private void confirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_confirmarActionPerformed
        try {
            if (resultado==null || !cuponCalculado.equals(txtCupon.getText().trim())) throw new Exception("Pulse Calcular para actualizar el cupón.");
            if (txtTransaccion.getText().trim().isEmpty()) throw new Exception("Escriba el número de transacción simulado.");
            if (modelo.CalculoPromociones.redondear(getMonto())!=resultado.total) throw new Exception("El monto pagado no coincide con el total.");
            confirmado=true; dispose();
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_confirmarActionPerformed

    private void cancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarActionPerformed
        dispose();
    }//GEN-LAST:event_cancelarActionPerformed

    public String getCupon() { return txtCupon.getText().trim(); }
    public String getMetodo() { return cmbMetodo.getSelectedItem().toString(); }
    public String getTransaccion() { return txtTransaccion.getText().trim(); }
    public double getMonto() { return Double.parseDouble(txtMonto.getText().trim().replace(',','.')); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblCupon;
    private javax.swing.JLabel lblMetodo;
    private javax.swing.JLabel lblTransaccion;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JTextField txtCupon;
    private javax.swing.JButton btnCalcular;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JComboBox<String> cmbMetodo;
    private javax.swing.JTextField txtTransaccion;
    private javax.swing.JLabel lblMonto;
    private javax.swing.JTextField txtMonto;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnCancelar;
    // End of variables declaration//GEN-END:variables
}
