package dba;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Mysql {
    public static Connection getConnection(){
         Connection cn = null;
        try {
            
            cn=DriverManager.getConnection("jdbc:mysql://localhost:3306/inventario_logistica", "root", "");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }catch(Exception e1){
            System.out.println("Error: " + e1.getMessage());
        }
    return  cn;
    }
}
