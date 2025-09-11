package ConvertirBase64ABinarioFilter;

import Filters.Filtro;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ConvertirArchivoBase64ABinario implements Filtro<String, List<String>> {

    @Override
    public List<String> execute(String rutaArchivoB64) {
        List<String> resultados = new ArrayList<>();
        try {
            Path pathEntrada = Paths.get(rutaArchivoB64);
            if (!Files.exists(pathEntrada)) {
                System.err.println("Error: El archivo no existe: " + pathEntrada);
                return resultados;
            }

            String base64Contenido = Files.readString(pathEntrada);
            byte[] bytesDecodificados = Base64.getDecoder().decode(base64Contenido);

            String baseDir = new File(
                    ConvertirArchivoBase64ABinario.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();

            Path outputDir = Paths.get(baseDir, "output", "ConvertirBase64ABinario");
            Files.createDirectories(outputDir);

            String nombreOriginal = pathEntrada.getFileName().toString();
            String nuevoNombre;
            int dotIndex = nombreOriginal.lastIndexOf('.');
            if (dotIndex != -1) {
                nuevoNombre = nombreOriginal.substring(0, dotIndex) + ".bin";
            } else {
                nuevoNombre = nombreOriginal + ".bin";
            }

            Path pathSalida = outputDir.resolve(nuevoNombre);

            Files.write(pathSalida, bytesDecodificados);

            resultados.add(pathSalida.toString());

        } catch (Exception e) {
            System.err.println("Error al decodificar el archivo Base64: " + e.getMessage());
        }
        return resultados;
    }

    public static void main(String[] args) {
        try {
            String ruta = (args.length > 0)
                    ? args[0]
                    : new BufferedReader(new InputStreamReader(System.in)).readLine();

            if (ruta == null || ruta.trim().isEmpty()) {
                System.err.println("No se proporcionó una ruta (ConvertirBase64ABinario).");
                System.exit(1);
            }

            ConvertirArchivoBase64ABinario filtro = new ConvertirArchivoBase64ABinario();
            List<String> salida = filtro.execute(ruta);

            if (!salida.isEmpty()) {
                salida.forEach(System.out::println);
            } else {
                System.err.println("\nLa decodificación falló.");
            }

        } catch (Exception ex) {
            System.err.println("Error fatal en la ejecución: " + ex.getMessage());
            System.exit(1);
        }
    }
}
