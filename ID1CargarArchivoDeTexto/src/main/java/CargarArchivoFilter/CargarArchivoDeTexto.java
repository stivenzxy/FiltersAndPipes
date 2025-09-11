package CargarArchivoFilter;

import Filters.Filtro;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class CargarArchivoDeTexto implements Filtro<String, List<String>> {

    @Override
    public List<String> execute(String archivo) {
        List<String> resultado = new ArrayList<>();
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

            resultado.add(rutaCargue.toAbsolutePath().toString());
            return resultado;

        } catch (Exception e) {
            System.err.println("Error al cargar archivo: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void main(String[] input) {
        try {
            String ruta = (input.length > 0)
                    ? input[0]
                    : new BufferedReader(new InputStreamReader(System.in)).readLine();

            CargarArchivoDeTexto filtro = new CargarArchivoDeTexto();
            List<String> salida = filtro.execute(ruta);

            if (salida != null && !salida.isEmpty()) {
                salida.forEach(System.out::println);
            } else {
                System.err.println("\nError al cargar el archivo.");
            }
        } catch (Exception ex) {
            System.err.println("Error en CargarArchivoDeTexto: " + ex.getMessage());
            System.exit(1);
        }
    }
}