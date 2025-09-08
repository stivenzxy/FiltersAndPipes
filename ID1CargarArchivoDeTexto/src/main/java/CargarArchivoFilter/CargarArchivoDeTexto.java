package CargarArchivoFilter;

import Filters.Filtro;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class CargarArchivoDeTexto implements Filtro<String, String> {

    @Override
    public String execute(String archivo) {
        try {
            File archivoOriginal = new File(archivo).getCanonicalFile();
            if (!archivoOriginal.exists()) {
                throw new FileNotFoundException("No existe: " + archivoOriginal.getAbsolutePath());
            }

            String directorioSalida = new File(CargarArchivoDeTexto.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation().toURI()).getParent();

            Path outputDir = Paths.get(directorioSalida, "output", "CargarArchivoDeTexto");
            Files.createDirectories(outputDir);

            Path rutaCargue = outputDir.resolve(archivoOriginal.getName());
            Files.copy(archivoOriginal.toPath(), rutaCargue, StandardCopyOption.REPLACE_EXISTING);

            return rutaCargue.toString();
        } catch (Exception e) {
            System.err.println("Error al cargar archivo: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] input) {
        try {
            String ruta = (input.length > 0)
                    ? input[0]
                    : new BufferedReader(new InputStreamReader(System.in)).readLine();

            CargarArchivoDeTexto filtro = new CargarArchivoDeTexto();
            String salida = filtro.execute(ruta);

            if (salida != null) {
                System.out.println(salida);
            }

        } catch (Exception ex) {
            System.err.println("Error en CargarArchivoDeTexto: " + ex.getMessage());
            System.exit(1);
        }
    }
}