import java.sql.*;
import java.io.*;

public class Database {
    private Connection con;

    public void connect() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521/XEPDB1", "ooad_user", "ooad_password");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void disconnect() {
        try {
            if (con != null) con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public Connection getConnection() {
        return con;
    }
    
    public boolean validateUser(int role, String username, String password) {
        try {
            String table = (role == 1) ? "cashiers" : "system.admins";
            PreparedStatement ps = con.prepareStatement("SELECT * FROM "+ table+" WHERE TRIM(LOWER(username)) = ? AND TRIM(password) = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public boolean productNameExists(String name, String description) {
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM system.products WHERE LOWER(product_name) = LOWER(?) AND LOWER(description) = LOWER(?)");
            ps.setString(1, name);
            ps.setString(2, description);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }    

    public boolean productExists(String id) {
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM system.products WHERE product_id = ?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
