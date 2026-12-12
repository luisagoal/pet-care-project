package co.petcare.modelo;

/** Etapa de vida usada por el filtro de edad del catálogo. */
public enum Etapa {
    CACHORRO, ADULTO, SENIOR;

    /** Menos de 12 meses es cachorro; hasta 84 meses (7 años) es adulto. */
    public static Etapa desdeMeses(int meses) {
        if (meses < 12) return CACHORRO;
        if (meses <= 84) return ADULTO;
        return SENIOR;
    }

    @Override
    public String toString() {
        String n = name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }
}
