package ConvertirBinarioABase64Filter;

import Filters.Filtro;
import java.util.Base64;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ConvertirArchivoBinarioABase64 implements Filtro<String, List<String>> {

    @Override
    public List<String> execute(String archivoBinario) {
        List<String> resultados = new ArrayList<>();
        try {
            Path pathEntrada = Paths.get(archivoBinario);
            if (!Files.exists(pathEntrada)) {
                System.err.println("Error: El archivo no existe en la ruta: " + pathEntrada);
                return resultados;
            }

            byte[] bytes = Files.readAllBytes(pathEntrada);
            String base64 = Base64.getEncoder().encodeToString(bytes);

            String baseDir = new File(
                    ConvertirArchivoBinarioABase64.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();

            Path outputDir = Paths.get(baseDir, "output", "ConvertirBinarioABase64");
            Files.createDirectories(outputDir);

            String nombreOriginal = pathEntrada.getFileName().toString();
            String nuevoNombre;
            int dotIndex = nombreOriginal.lastIndexOf('.');
            if (dotIndex != -1) {
                nuevoNombre = nombreOriginal.substring(0, dotIndex) + ".b64";
            } else {
                nuevoNombre = nombreOriginal + ".b64";
            }

            Path pathSalida = outputDir.resolve(nuevoNombre);

            Files.writeString(pathSalida, base64, StandardCharsets.UTF_8);
            resultados.add(pathSalida.toString());

        } catch (Exception e) {
            System.err.println("Error en ConvertirBinarioABase64: " + e.getMessage());
        }
        return resultados;
    }

    public static void main(String[] args) {
        try {
            String ruta = (args.length > 0)
                    ? args[0]
                    : new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();

            if (ruta == null || ruta.trim().isEmpty()){
                System.err.println("No se proporcionó una ruta (ConvertirBinarioABase64).");
                System.exit(1);
            }

            ConvertirArchivoBinarioABase64 filtro = new ConvertirArchivoBinarioABase64();
            List<String> salida = filtro.execute(ruta);

            if (!salida.isEmpty()) {
                salida.forEach(System.out::println);
            } else {
                System.err.println("\nLa conversión falló.");
            }

        } catch (Exception ex) {
            System.err.println("Error fatal en la ejecución: " + ex.getMessage());
            System.exit(1);
        }
    }
}
