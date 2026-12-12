package co.petcare.repositorio;

import co.petcare.modelo.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

/**
 * Agrupa las "tablas" del sistema y las guarda en un archivo para que los
 * datos sobrevivan al cerrar el programa (RNF-05). En el prototipo web esta
 * función la cumplía localStorage.
 */
public class BaseDatos implements Serializable {
    private static final long serialVersionUID = 1L;

    private final RepositorioMemoria<Usuario> usuarios = new RepositorioMemoria<>();
    private final RepositorioMemoria<Mascota> mascotas = new RepositorioMemoria<>();
    private final RepositorioMemoria<Solicitud> solicitudes = new RepositorioMemoria<>();
    private final RepositorioMemoria<Fundacion> fundaciones = new RepositorioMemoria<>();
    private transient Path archivo;

    public Repositorio<Usuario> usuarios() { return usuarios; }
    public Repositorio<Mascota> mascotas() { return mascotas; }
    public Repositorio<Solicitud> solicitudes() { return solicitudes; }
    public Repositorio<Fundacion> fundaciones() { return fundaciones; }

    /** Abre la base desde el archivo; si no existe, la crea con los datos semilla. */
    public static BaseDatos abrir(Path archivo) {
        BaseDatos db = null;
        if (archivo != null && Files.exists(archivo)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(archivo))) {
                db = (BaseDatos) in.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("No se pudo leer " + archivo + "; se restauran los datos de ejemplo.");
            }
        }
        if (db == null) db = semilla();
        db.archivo = archivo;
        return db;
    }

    public void guardar() {
        if (archivo == null) return;
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.err.println("No se pudo guardar la base de datos: " + e.getMessage());
        }
    }

    /** Mismos datos de ejemplo que el prototipo web (función SEMILLA). */
    public static BaseDatos semilla() {
        BaseDatos db = new BaseDatos();
        db.fundaciones.guardar(new Fundacion(1, "Fundación Huellitas", "Bogotá"));
        db.fundaciones.guardar(new Fundacion(2, "Refugio Patitas del Magdalena", "Girardot"));

        String clave = "petcare123";
        db.usuarios.guardar(new Administrador("Administrador PetCare", "admin@petcare.co", clave, "Bogotá", LocalDate.parse("2026-08-04")));
        db.usuarios.guardar(new UsuarioFundacion("Fundación Huellitas", "fundacion@petcare.co", clave, "Bogotá", LocalDate.parse("2026-08-05"), 1));
        db.usuarios.guardar(new Adoptante("Laura Gómez", "adoptante@petcare.co", clave, "Bogotá", LocalDate.parse("2026-09-12")));
        db.usuarios.guardar(new Adoptante("Andrés Rojas", "andres.rojas@correo.co", clave, "Soacha", LocalDate.parse("2026-09-30")));
        db.usuarios.guardar(new UsuarioFundacion("Refugio Patitas", "patitas@petcare.co", clave, "Girardot", LocalDate.parse("2026-08-20"), 2));

        var V = Salud.VACUNADO; var D = Salud.DESPARASITADO; var E = Salud.ESTERILIZADO;
        List<Mascota> lista = List.of(
            new Mascota("Toby", "Criollo", 24, "Macho", Tamano.MEDIANO, EnumSet.of(V), "Juguetón y muy sociable con otros perros. Camina bien con correa.", 1),
            new Mascota("Luna", "Criolla", 5, "Hembra", Tamano.PEQUENO, EnumSet.of(D), "Cachorra curiosa, rescatada en Kennedy. Necesita familia con tiempo para educarla.", 1),
            new Mascota("Max", "Labrador mestizo", 48, "Macho", Tamano.GRANDE, EnumSet.of(V, D, E), "Tranquilo y obediente. Ideal para casa con patio.", 1),
            new Mascota("Canela", "Beagle mestiza", 36, "Hembra", Tamano.MEDIANO, EnumSet.of(V, E), "Muy olfateadora y cariñosa con niños.", 2),
            new Mascota("Rocky", "Pastor alemán mestizo", 96, "Macho", Tamano.GRANDE, EnumSet.of(V, D), "Perro senior, calmado. Busca un hogar para sus años dorados.", 2),
            new Mascota("Nala", "Criolla", 14, "Hembra", Tamano.PEQUENO, EnumSet.of(V, D, E), "Activa y alegre, se adapta bien a apartamento.", 1),
            new Mascota("Bruno", "Bóxer mestizo", 8, "Macho", Tamano.MEDIANO, EnumSet.of(V), "Cachorro enérgico, necesita paseos largos todos los días.", 2),
            new Mascota("Kira", "Husky mestiza", 60, "Hembra", Tamano.GRANDE, EnumSet.of(V, E), "Independiente y muy expresiva. Prefiere clima frío como el de Bogotá.", 1),
            new Mascota("Copito", "French poodle mestizo", 120, "Macho", Tamano.PEQUENO, EnumSet.of(V, D, E), "Abuelito tierno y tranquilo, perfecto para compañía.", 2));
        lista.forEach(db.mascotas::guardar);

        Solicitud s1 = new Solicitud(4, 2, LocalDate.parse("2026-10-21"), new FormularioPostulacion(
            "310 555 0142", "Apartamento", false, "Un gato adulto", 4,
            "Vivo con mi pareja, trabajamos en modalidad híbrida y queremos darle un hogar a una cachorra.", true));
        Solicitud s2 = new Solicitud(3, 4, LocalDate.parse("2026-10-02"), new FormularioPostulacion(
            "300 555 0199", "Casa", true, "Ninguna", 3,
            "Tengo experiencia con beagles y mis hijos quieren una compañera de juegos.", true));
        db.solicitudes.guardar(s1);
        db.solicitudes.guardar(s2);
        s2.aprobar();
        db.mascotas.buscarPorId(2).ifPresent(Mascota::recibirPostulacion);   // Luna: En proceso
        db.mascotas.buscarPorId(4).ifPresent(Mascota::marcarAdoptada);       // Canela: Adoptado
        return db;
    }
}
