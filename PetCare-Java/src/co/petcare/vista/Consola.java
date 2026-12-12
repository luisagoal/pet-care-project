package co.petcare.vista;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Utilidades de lectura y escritura en la terminal. */
public class Consola {
    private final BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    public String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        try {
            String linea = in.readLine();
            if (linea == null) throw new FinDeEntrada();
            if (System.console() == null) System.out.println(linea);   // entrada redirigida: se muestra lo leído
            return linea.trim();
        } catch (IOException e) {
            throw new FinDeEntrada();
        }
    }

    public int leerEntero(String etiqueta, int min, int max) {
        while (true) {
            String t = leer(etiqueta);
            try {
                int n = Integer.parseInt(t);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignorado) { }
            error("Escribe un número entre " + min + " y " + max + ".");
        }
    }

    public boolean confirmar(String pregunta) {
        return leer(pregunta + " (s/n)").toLowerCase().startsWith("s");
    }

    /** Muestra las opciones numeradas y devuelve el índice elegido (0 = volver/salir). */
    public int menu(String titulo, List<String> opciones, String opcionCero) {
        titulo(titulo);
        for (int i = 0; i < opciones.size(); i++) System.out.printf("  %d. %s%n", i + 1, opciones.get(i));
        System.out.printf("  0. %s%n", opcionCero);
        return leerEntero("Opción", 0, opciones.size());
    }

    public <E extends Enum<E>> E elegir(String etiqueta, E[] valores, boolean permiteVacio) {
        StringBuilder sb = new StringBuilder(etiqueta + " [");
        if (permiteVacio) sb.append("0=Cualquiera, ");
        for (int i = 0; i < valores.length; i++) sb.append(i + 1).append('=').append(valores[i]).append(i < valores.length - 1 ? ", " : "]");
        int n = leerEntero(sb.toString(), permiteVacio ? 0 : 1, valores.length);
        return n == 0 ? null : valores[n - 1];
    }

    public void titulo(String t) { System.out.println("\n=== " + t + " ==="); }
    public void info(String m) { System.out.println("  " + m); }
    public void exito(String m) { System.out.println("  ✔ " + m); }
    public void error(String m) { System.out.println("  ✖ " + m); }

    public void errores(Map<String, String> errores) { errores.values().forEach(this::error); }

    /** Se lanza cuando la entrada estándar se cierra (fin del programa). */
    public static class FinDeEntrada extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
