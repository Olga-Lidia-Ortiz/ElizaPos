package modelo;

import java.time.LocalDateTime;

/** Guarda quién está dentro del sistema en esta ventana (usuario + sesión abierta en la BD). */
public final class SesionActual {

    /** Horas que dura una sesión antes de caducar (el local trabaja de 7am a 8pm). */
    public static final int HORAS_VIGENCIA = 12;

    private static Usuario usuario;
    private static int sesionId;
    private static LocalDateTime inicio;
    private static LocalDateTime caducidad;

    private SesionActual() {}

    public static void iniciar(Usuario u, int idSesion, LocalDateTime fechaInicio, LocalDateTime fechaCaducidad) {
        usuario = u;
        sesionId = idSesion;
        inicio = fechaInicio;
        caducidad = fechaCaducidad;
    }

    public static void limpiar() {
        usuario = null;
        sesionId = 0;
        inicio = null;
        caducidad = null;
    }

    public static boolean haySesion() { return usuario != null && sesionId > 0; }
    public static Usuario getUsuario() { return usuario; }
    public static int getSesionId() { return sesionId; }
    public static LocalDateTime getInicio() { return inicio; }
    public static LocalDateTime getCaducidad() { return caducidad; }

    public static boolean esAdmin() {
        return usuario != null && usuario.getRol() != null
                && usuario.getRol().toLowerCase().startsWith("admin");
    }
}
