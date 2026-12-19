package DAO;

import Conexion.Conexion;
import modelo.Sesion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la bitácora de sesiones. Todas las fechas se guardan como hora local (sin conversión de zona). */
public class SesionDAO {

    /** Registra el inicio de sesión. Devuelve el id de la sesión o -1 si falla. */
    public int iniciarSesion(int usuarioId, LocalDateTime inicio, LocalDateTime caducidad) {
        String sql = "INSERT INTO sesiones (usuario_id, fecha_inicio, fecha_caducidad, estado) VALUES (?, ?, ?, 'ACTIVA')";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, usuarioId);
            ps.setObject(2, inicio);
            ps.setObject(3, caducidad);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** Registra la salida: fecha/hora de salida, duración y motivo (CERRADA, CADUCADA...). Solo si sigue abierta. */
    public boolean cerrarSesion(int sesionId, LocalDateTime salida, String estado) {
        String sql = "UPDATE sesiones SET fecha_salida = ?, duracion_segundos = TIMESTAMPDIFF(SECOND, fecha_inicio, ?), estado = ? "
                   + "WHERE id = ? AND fecha_salida IS NULL";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, salida);
            ps.setObject(2, salida);
            ps.setString(3, estado);
            ps.setInt(4, sesionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cierra sesiones que quedaron abiertas por un apagón o cierre forzado: las del mismo usuario
     * y cualquiera ya caducada. La salida se estima como el menor entre ahora y la caducidad.
     */
    public void cerrarSesionesAbandonadas(int usuarioId, LocalDateTime ahora) {
        String sql = "UPDATE sesiones SET fecha_salida = LEAST(?, fecha_caducidad), "
                   + "duracion_segundos = TIMESTAMPDIFF(SECOND, fecha_inicio, LEAST(?, fecha_caducidad)), estado = 'INTERRUMPIDA' "
                   + "WHERE fecha_salida IS NULL AND (usuario_id = ? OR fecha_caducidad < ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, ahora);
            ps.setObject(2, ahora);
            ps.setInt(3, usuarioId);
            ps.setObject(4, ahora);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Última sesión ya cerrada del usuario (excluye la actual), o null si es su primer acceso. */
    public Sesion ultimaSesionCerrada(int usuarioId, int excluirSesionId) {
        String sql = "SELECT s.*, u.nombre AS nombre_usuario FROM sesiones s JOIN usuarios u ON u.id = s.usuario_id "
                   + "WHERE s.usuario_id = ? AND s.id <> ? AND s.fecha_salida IS NOT NULL ORDER BY s.fecha_inicio DESC LIMIT 1";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, excluirSesionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Duración total (segundos) acumulada por el usuario en todas sus sesiones cerradas. */
    public long tiempoTotalUsuario(int usuarioId) {
        String sql = "SELECT COALESCE(SUM(duracion_segundos), 0) FROM sesiones WHERE usuario_id = ? AND fecha_salida IS NOT NULL";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Sesiones iniciadas entre dos fechas. Si usuarioId es null trae las de todos los usuarios. */
    public List<Sesion> listarPorRango(LocalDate desde, LocalDate hasta, Integer usuarioId) {
        List<Sesion> lista = new ArrayList<>();
        String sql = "SELECT s.*, u.nombre AS nombre_usuario FROM sesiones s JOIN usuarios u ON u.id = s.usuario_id "
                   + "WHERE s.fecha_inicio >= ? AND s.fecha_inicio < ? "
                   + (usuarioId != null ? "AND s.usuario_id = ? " : "")
                   + "ORDER BY s.fecha_inicio DESC";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, desde.atStartOfDay());
            ps.setObject(2, hasta.plusDays(1).atStartOfDay());
            if (usuarioId != null) ps.setInt(3, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Sesion mapear(ResultSet rs) throws SQLException {
        Sesion s = new Sesion();
        s.setId(rs.getInt("id"));
        s.setUsuarioId(rs.getInt("usuario_id"));
        s.setNombreUsuario(rs.getString("nombre_usuario"));
        s.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
        s.setFechaSalida(rs.getObject("fecha_salida", LocalDateTime.class));
        long dur = rs.getLong("duracion_segundos");
        s.setDuracionSegundos(rs.wasNull() ? null : dur);
        s.setFechaCaducidad(rs.getObject("fecha_caducidad", LocalDateTime.class));
        s.setEstado(rs.getString("estado"));
        return s;
    }
}
