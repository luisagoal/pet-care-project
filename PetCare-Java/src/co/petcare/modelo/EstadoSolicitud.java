package co.petcare.modelo;

/** Una solicitud nace Pendiente y termina Aprobada o Rechazada. */
public enum EstadoSolicitud {
    PENDIENTE("Pendiente", "La fundación está revisando tu postulación."),
    APROBADA("Aprobada", "¡Aprobada! La fundación te contactará para coordinar la entrega y el seguimiento."),
    RECHAZADA("Rechazada", "La fundación no aprobó esta postulación. Puedes postularte a otro perro.");

    private final String etiqueta;
    private final String mensaje;

    EstadoSolicitud(String etiqueta, String mensaje) {
        this.etiqueta = etiqueta;
        this.mensaje = mensaje;
    }

    /** Texto que se le muestra al adoptante en "Mis solicitudes". */
    public String getMensaje() { return mensaje; }

    @Override
    public String toString() { return etiqueta; }
}
