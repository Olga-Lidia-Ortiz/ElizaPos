package controlador;

import DAO.SesionDAO;
import DAO.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.SesionActual;
import modelo.Usuario;

import java.io.IOException;
import java.time.LocalDateTime;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnIngresar;

    @FXML
    void iniciarSesion(ActionEvent event) {
        String usuarioStr = txtUsuario.getText().trim();
        String passwordStr = txtPassword.getText().trim();

        // Valida que los campos no estén vacíos
        if (usuarioStr.isEmpty() || passwordStr.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos Vacíos", "Por favor, ingrese su usuario y contraseña.");
            return;
        }

        // Llama al DAO para validar en la base de datos
        UsuarioDAO dao = new UsuarioDAO();
        Usuario usuarioAutenticado = dao.login(usuarioStr, passwordStr);

        if (usuarioAutenticado != null) {
            // Registra el inicio de sesión (fecha y hora de inicio + fecha de caducidad)
            SesionDAO sesionDAO = new SesionDAO();
            LocalDateTime ahora = LocalDateTime.now();
            sesionDAO.cerrarSesionesAbandonadas(usuarioAutenticado.getId(), ahora);
            LocalDateTime caducidad = ahora.plusHours(SesionActual.HORAS_VIGENCIA);
            int sesionId = sesionDAO.iniciarSesion(usuarioAutenticado.getId(), ahora, caducidad);
            if (sesionId < 0) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de sesión",
                        "No se pudo registrar el inicio de sesión. Verifique que la tabla 'sesiones' exista (database/elizapos_completo.sql).");
                return;
            }
            SesionActual.iniciar(usuarioAutenticado, sesionId, ahora, caducidad);

            try {
                // 1. Carga e inicia la ventana principal
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MenuPrincipal.fxml"));
                Parent root = loader.load();
                MenuPrincipalController menu = loader.getController();
                
                Stage mainStage = new Stage();
                mainStage.setTitle("Punto de Venta - Papelería Elizabeth");
                mainStage.setScene(new Scene(root));
                // Si cierran la ventana con la X también se registra la salida
                mainStage.setOnHidden(e -> menu.finalizarSesion("CERRADA"));
                mainStage.show();

                // 2. Cierra la ventana actual de Login
                Stage loginStage = (Stage) btnIngresar.getScene().getWindow();
                loginStage.close();

            } catch (IOException e) {
                sesionDAO.cerrarSesion(sesionId, LocalDateTime.now(), "CERRADA");
                SesionActual.limpiar();
                e.printStackTrace(); // Imprime el error exacto en la consola de NetBeans
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Carga", "No se pudo abrir la ventana principal: " + e.getMessage());
            }
            
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Acceso Denegado", "El usuario o la contraseña son incorrectos.");
        }
    }

    // Método auxiliar para mostrar alertas flotantes
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}