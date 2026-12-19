
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class calseejem {
    
    // Método para obtener la conexión
    public static Connection conectar() {
        /* IMPORTANTE: Ajusta el usuario y contraseña según tu SQL Server. 
           Si usas autenticación de Windows, la URL cambia un poco. */
        String url = "jdbc:sqlserver://localhost:1433;databaseName=papeleria;encrypt=true;trustServerCertificate=true;";
        String usuario = "sa"; // Cambia esto si tu usuario es diferente
        String password = "123456"; // Pon la contraseña de tu SQL Server
        
        Connection conexion = null;
        
        try {
            conexion = DriverManager.getConnection(url, usuario, password);
            System.out.println("¡Éxito! El driver funciona y nos conectamos a la papelería.");
        } catch (SQLException e) {
            System.out.println("Ups, hubo un error de conexión: " + e.getMessage());
        }
        
        return conexion;
    }

    // Usamos este main solo para hacer la prueba rápida hoy
    public static void main(String[] args) {
        conectar();
    }
}