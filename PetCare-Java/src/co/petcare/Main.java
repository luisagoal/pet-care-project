package co.petcare;

import co.petcare.api.ApiRest;
import co.petcare.repositorio.BaseDatos;
import co.petcare.vista.AplicacionConsola;
import java.nio.file.Path;

/** Punto de entrada de PetCare App (versión Java orientada a objetos). */
public class Main {
    public static void main(String[] args) {
        Path archivo = Path.of(args.length > 0 ? args[0] : "petcare.dat");
        BaseDatos db = BaseDatos.abrir(archivo);
        new AplicacionConsola(new ApiRest(db)).iniciar();
    }
}
