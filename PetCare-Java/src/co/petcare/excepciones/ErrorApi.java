package co.petcare.excepciones;

/**
 * Error de negocio con su código HTTP (401, 403, 404, 409...).
 * Equivale a la clase ErrorApi del prototipo en JavaScript.
 */
public class ErrorApi extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int codigo;

    public ErrorApi(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public int getCodigo() { return codigo; }

    public static ErrorApi noAutorizado(String m) { return new ErrorApi(401, m); }
    public static ErrorApi prohibido(String m) { return new ErrorApi(403, m); }
    public static ErrorApi noEncontrado(String m) { return new ErrorApi(404, m); }
    public static ErrorApi conflicto(String m) { return new ErrorApi(409, m); }
}
