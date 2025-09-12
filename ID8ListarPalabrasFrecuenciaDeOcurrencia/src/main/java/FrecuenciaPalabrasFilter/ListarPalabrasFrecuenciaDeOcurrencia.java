package FrecuenciaPalabrasFilter;

import Filters.Filtro;
import org.apache.commons.io.FileUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ListarPalabrasFrecuenciaDeOcurrencia implements Filtro<String, List<String>> {

    private static final Pattern PALABRA = Pattern.compile("[A-Za-zÁÉÍÓÚáéíóúÑñ0-9_]+");

    @Override
    public List<String> execute(String ruta) {
        List<String> resultados = new ArrayList<>();
        try {
            if (ruta == null || ruta.isBlank()) return resultados;

            Path path = Paths.get(ruta.trim());
            if (!Files.exists(path)) {
                System.err.println("La ruta no existe: " + ruta);
                return resultados;
            }

            Collection<File> archivos;
            if (Files.isDirectory(path)) {
                archivos = FileUtils.listFiles(path.toFile(), new String[]{"txt", "java", "md", "log"}, true);
            } else {
                archivos = List.of(path.toFile());
            }

            Map<String, Integer> conteo = new HashMap<>();
            for (File archivo : archivos) {
                if (!archivo.isFile()) continue;
                String contenido = FileUtils.readFileToString(archivo, StandardCharsets.UTF_8);
                Matcher m = PALABRA.matcher(contenido);
                while (m.find()) {
                    String w = m.group().toLowerCase(Locale.ROOT);
                    conteo.merge(w, 1, Integer::sum);
                }
            }

            String baseDir = new File(
                    ListarPalabrasFrecuenciaDeOcurrencia.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();
            Path outputDir = Paths.get(baseDir, "output", "ListarPalabrasFrecuenciaDeOcurrencia");
            Files.createDirectories(outputDir);

            String nombreArchivo = path.getFileName().toString();
            String nombreBase = nombreArchivo;
            int dotIndex = nombreArchivo.lastIndexOf('.');
            if (dotIndex != -1) {
                nombreBase = nombreArchivo.substring(0, dotIndex);
            }
            String timestamp = String.valueOf(System.currentTimeMillis());
            Path salida = outputDir.resolve(nombreBase + "_frecuencias_" + timestamp + ".csv");
            List<String> lineas = new ArrayList<>();
            lineas.add("palabra,frecuencia");

            conteo.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .forEach(e -> lineas.add(e.getKey() + "," + e.getValue()));

            FileUtils.writeLines(salida.toFile(), StandardCharsets.UTF_8.name(), lineas);
            resultados.add(salida.toAbsolutePath().toString());

        } catch (Exception e) {
            System.err.println("Error en ListarPalabrasFrecuenciaDeOcurrencia: " + e.getMessage());
        }
        return resultados;
    }

    public static void main(String[] args) {
        try {
            String entrada = (args.length > 0)
                    ? args[0]
                    : new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();

            if (entrada == null || entrada.isBlank()) {
                System.err.println("Uso: java -jar ID8.jar <directorio_o_archivo>");
                System.exit(1);
            }

            ListarPalabrasFrecuenciaDeOcurrencia filtro = new ListarPalabrasFrecuenciaDeOcurrencia();
            List<String> salida = filtro.execute(entrada);
            if (!salida.isEmpty()) {
                salida.forEach(System.out::println);
            }
        } catch (Exception ex) {
            System.err.println("Error fatal: " + ex.getMessage());
            System.exit(1);
        }
    }
}



