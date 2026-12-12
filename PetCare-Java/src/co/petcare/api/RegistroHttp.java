package co.petcare.api;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Una línea del registro HTTP que ve el administrador. */
public class RegistroHttp {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final String hora;
    private final String metodo;
    private final String url;
    private final int codigo;
    private final long milisegundos;

    public RegistroHttp(String metodo, String url, int codigo, long milisegundos) {
        this.hora = LocalTime.now().format(HORA);
        this.metodo = metodo;
        this.url = url;
        this.codigo = codigo;
        this.milisegundos = milisegundos;
    }

    public int getCodigo() { return codigo; }

    @Override
    public String toString() {
        return String.format("%s  %-6s %-24s %d %-14s %3d ms", hora, metodo, url, codigo,
                ApiRest.nombreHttp(codigo), milisegundos);
    }
}
