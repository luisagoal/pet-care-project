package co.petcare.modelo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Datos que diligencia el adoptante. Valida cada campo y devuelve los
 * errores por campo, igual que el formulario del prototipo (RNF-03).
 */
public class FormularioPostulacion {
    private static final Pattern CELULAR_CO = Pattern.compile("^3\\d{2}\\s?\\d{3}\\s?\\d{4}$");

    private final String telefono;
    private final String vivienda;
    private final Boolean patio;
    private final String otrasMascotas;
    private final Integer horasSolo;
    private final String motivo;
    private final boolean seguimiento;

    public FormularioPostulacion(String telefono, String vivienda, Boolean patio, String otrasMascotas,
                                 Integer horasSolo, String motivo, boolean seguimiento) {
        this.telefono = telefono == null ? "" : telefono.trim();
        this.vivienda = vivienda == null ? "" : vivienda.trim();
        this.patio = patio;
        this.otrasMascotas = otrasMascotas == null ? "" : otrasMascotas.trim();
        this.horasSolo = horasSolo;
        this.motivo = motivo == null ? "" : motivo.trim();
        this.seguimiento = seguimiento;
    }

    /** @return mapa campo -> mensaje de error; vacío si el formulario es válido. */
    public Map<String, String> validar() {
        Map<String, String> e = new LinkedHashMap<>();
        if (!CELULAR_CO.matcher(telefono).matches())
            e.put("telefono", "Escribe un celular colombiano de 10 dígitos (ej: 310 555 0142).");
        if (vivienda.isEmpty()) e.put("vivienda", "Selecciona el tipo de vivienda.");
        if (patio == null) e.put("patio", "Indica si la vivienda tiene patio.");
        if (horasSolo == null || horasSolo < 0 || horasSolo > 24) e.put("horasSolo", "Indica un número entre 0 y 24.");
        if (motivo.length() < 30) e.put("motivo", "Cuéntanos un poco más (mínimo 30 caracteres).");
        if (!seguimiento) e.put("seguimiento", "Debes aceptar el seguimiento post-adopción.");
        return e;
    }

    public String getTelefono() { return telefono; }
    public String getVivienda() { return vivienda; }
    public boolean isPatio() { return Boolean.TRUE.equals(patio); }
    public String getOtrasMascotas() { return otrasMascotas; }
    public int getHorasSolo() { return horasSolo == null ? 0 : horasSolo; }
    public String getMotivo() { return motivo; }
    public boolean isSeguimiento() { return seguimiento; }
}
