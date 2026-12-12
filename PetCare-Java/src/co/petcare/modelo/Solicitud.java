package co.petcare.modelo;

import java.time.LocalDate;

/** Postulación de un adoptante para una mascota concreta. */
public class Solicitud extends Entidad {
    private static final long serialVersionUID = 1L;
    private final int usuarioId;
    private final int mascotaId;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;
    private final LocalDate fecha;
    private final String telefono;
    private final String vivienda;
    private final boolean patio;
    private final String otrasMascotas;
    private final int horasSolo;
    private final String motivo;
    private final boolean seguimiento;

    public Solicitud(int usuarioId, int mascotaId, LocalDate fecha, FormularioPostulacion f) {
        this.usuarioId = usuarioId;
        this.mascotaId = mascotaId;
        this.fecha = fecha;
        this.telefono = f.getTelefono();
        this.vivienda = f.getVivienda();
        this.patio = f.isPatio();
        this.otrasMascotas = f.getOtrasMascotas();
        this.horasSolo = f.getHorasSolo();
        this.motivo = f.getMotivo();
        this.seguimiento = f.isSeguimiento();
    }

    public boolean estaPendiente() { return estado == EstadoSolicitud.PENDIENTE; }

    public void aprobar() { cambiar(EstadoSolicitud.APROBADA); }
    public void rechazar() { cambiar(EstadoSolicitud.RECHAZADA); }

    private void cambiar(EstadoSolicitud nuevo) {
        if (!estaPendiente()) throw new IllegalStateException("La solicitud ya fue evaluada.");
        estado = nuevo;
    }

    public int getUsuarioId() { return usuarioId; }
    public int getMascotaId() { return mascotaId; }
    public EstadoSolicitud getEstado() { return estado; }
    public LocalDate getFecha() { return fecha; }
    public String getTelefono() { return telefono; }
    public String getVivienda() { return vivienda; }
    public boolean isPatio() { return patio; }
    public String getOtrasMascotas() { return otrasMascotas; }
    public int getHorasSolo() { return horasSolo; }
    public String getMotivo() { return motivo; }
    public boolean isSeguimiento() { return seguimiento; }
}
