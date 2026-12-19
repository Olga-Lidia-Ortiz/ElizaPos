package DAO;
import Conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Usuario;

public class UsuarioDAO {
    
    // Método para validar el login
    public Usuario login(String usuario, String password) {
        Usuario usu = null;
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND password = ?";
        
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, usuario);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usu = new Usuario();
                    usu.setId(rs.getInt("id"));
                    usu.setNombre(rs.getString("nombre"));
                    usu.setUsuario(rs.getString("usuario"));
                    usu.setPassword(rs.getString("password"));
                    usu.setRol(rs.getString("rol"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en el login: " + e.getMessage());
        }
        return usu;
    }
}