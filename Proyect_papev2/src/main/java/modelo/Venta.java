package modelo;

import java.sql.Timestamp;

public class Venta {
    private int idVenta;
    private int usuarioId;
    private int clienteId;
    private String nombreCliente;
    private double total;
    private String metodoPago;
    private Timestamp fecha;

    public Venta() {}

    public Venta(int idVenta, int usuarioId, int clienteId, String nombreCliente, double total, String metodoPago, Timestamp fecha) {
        this.idVenta = idVenta;
        this.usuarioId = usuarioId;
        this.clienteId = clienteId;
        this.nombreCliente = nombreCliente;
        this.total = total;
        this.metodoPago = metodoPago;
        this.fecha = fecha;
    }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
}