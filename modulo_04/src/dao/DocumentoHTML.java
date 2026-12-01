package dao;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.table.TableModel;

public class DocumentoHTML {
    public static String escapar(Object valor) {
        if (valor==null) return "";
        return valor.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
    public static void guardar(File archivo,String titulo,String descripcion,TableModel tabla) throws Exception {
        StringBuilder html=new StringBuilder("<!doctype html><html lang='es'><meta charset='utf-8'><title>");
        html.append(escapar(titulo)).append("</title><style>body{font:15px Arial;margin:35px;color:#222}table{border-collapse:collapse;width:100%}td,th{border:1px solid #aaa;padding:9px;text-align:left}th{background:#eee}@media print{button{display:none}}</style><h1>");
        html.append(escapar(titulo)).append("</h1><p>").append(escapar(descripcion)).append("</p><button onclick='window.print()'>Imprimir o guardar PDF</button><table><thead><tr>");
        for (int c=0;c<tabla.getColumnCount();c++) html.append("<th>").append(escapar(tabla.getColumnName(c))).append("</th>");
        html.append("</tr></thead><tbody>");
        for (int f=0;f<tabla.getRowCount();f++) {
            html.append("<tr>");
            for (int c=0;c<tabla.getColumnCount();c++) html.append("<td>").append(escapar(tabla.getValueAt(f,c))).append("</td>");
            html.append("</tr>");
        }
        html.append("</tbody></table><p>Sistema de Ventas. Comprobante académico de pago simulado.</p></html>");
        Files.writeString(archivo.toPath(),html.toString(),StandardCharsets.UTF_8);
    }
}
