package co.petcare.api;

/** Respuesta de la API: código HTTP y datos (o mensaje de error). */
public class Respuesta<T> {
    private final int codigo;
    private final T datos;
    private final String mensaje;

    private Respuesta(int codigo, T datos, String mensaje) {
        this.codigo = codigo;
        this.datos = datos;
        this.mensaje = mensaje;
    }

    public static <T> Respuesta<T> ok(int codigo, T datos) { return new Respuesta<>(codigo, datos, null); }
    public static <T> Respuesta<T> error(int codigo, String mensaje) { return new Respuesta<>(codigo, null, mensaje); }

    public boolean esExitosa() { return codigo < 400; }
    public int getCodigo() { return codigo; }
    public T getDatos() { return datos; }
    public String getMensaje() { return mensaje; }
}
