package CargarArchivoFilter;

import Filters.Filtro;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CargarArchivoDeTexto implements Filtro<String, List<String>> {

    @Override
    public List<String> execute(String archivo) {
        List<String> lineas = new ArrayList<>();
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

            try (BufferedReader br = new BufferedReader(new FileReader(rutaCargue.toFile()))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    lineas.add(linea);
                }
            }

            return lineas;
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
            List<String> salida = filtro.execute(ruta);

            for (String linea : salida) {
                System.out.println(linea);
            }
        } catch (Exception ex) {
            System.err.println("Error en CargarArchivoDeTexto: " + ex.getMessage());
            System.exit(1);
        }
    }
}