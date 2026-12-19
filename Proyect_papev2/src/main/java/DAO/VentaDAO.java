package DAO;

import Conexion.Conexion;
import modelo.Venta;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public boolean registrarVenta(Venta venta) {
        String sqlVenta = "INSERT INTO ventas (usuario_id, cliente_id, total, metodo_pago) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sqlVenta)) {
            ps.setInt(1, venta.getUsuarioId());
            if (venta.getClienteId() > 0) {
                ps.setInt(2, venta.getClienteId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setDouble(3, venta.getTotal());
            ps.setString(4, venta.getMetodoPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Venta> obtenerVentasPorRango(LocalDate inicio, LocalDate fin) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.id, v.fecha, COALESCE(c.nombre, 'Cliente Mostrador') AS cliente_nombre, v.metodo_pago, v.total " +
                     "FROM ventas v LEFT JOIN clientes c ON v.cliente_id = c.id " +
                     "WHERE DATE(v.fecha) BETWEEN ? AND ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setIdVenta(rs.getInt("id"));
                    v.setFecha(rs.getTimestamp("fecha"));
                    v.setNombreCliente(rs.getString("cliente_nombre"));
                    v.setMetodoPago(rs.getString("metodo_pago"));
                    v.setTotal(rs.getDouble("total"));
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}