package modelo;

import java.time.LocalDateTime;

/** Registro de una sesión de un usuario en el sistema (bitácora). */
public class Sesion {
    private int id;
    private int usuarioId;
    private String nombreUsuario;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaSalida;      // null si la sesión sigue abierta
    private Long duracionSegundos;          // null si la sesión sigue abierta
    private LocalDateTime fechaCaducidad;
    private String estado;

    public Sesion() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDateTime fechaSalida) { this.fechaSalida = fechaSalida; }

    public Long getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(Long duracionSegundos) { this.duracionSegundos = duracionSegundos; }

    public LocalDateTime getFechaCaducidad() { return fechaCaducidad; }
    public void setFechaCaducidad(LocalDateTime fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /** Formatea segundos como HH:mm:ss (las horas pueden pasar de 24). */
    public static String formatoDuracion(long segundos) {
        if (segundos < 0) segundos = 0;
        return String.format("%02d:%02d:%02d", segundos / 3600, (segundos % 3600) / 60, segundos % 60);
    }
}
