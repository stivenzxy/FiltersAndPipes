package BuscarPalabraEnArchivoTextoFilter;

import Filters.Filtro;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BuscarPalabraEnArchivoTexto implements Filtro<String, List<String>> {

    private final String palabraABuscar;

    public BuscarPalabraEnArchivoTexto(String palabraABuscar) {
        this.palabraABuscar = palabraABuscar;
    }

    @Override
    public List<String> execute(String rutaDirectorio) {
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        try {

            File[] archivos = new File(rutaDirectorio).listFiles(f -> f.isFile() && esUtf8Valido(f.toPath()));

            if (archivos == null || archivos.length == 0) {
                System.err.println("No se encontraron archivos de texto (UTF-8) en el directorio.");
                return new ArrayList<>();
            }
            System.err.println("Buscando '" + palabraABuscar + "' en " + archivos.length + " archivos...");

            List<Future<String>> futures = new ArrayList<>();
            for (File archivo : archivos) {
                futures.add(executor.submit(() -> buscarEnArchivo(archivo.toPath())));
            }

            List<String> archivosEncontrados = new ArrayList<>();
            for (Future<String> future : futures) {
                String resultado = future.get();
                if (resultado != null) {
                    archivosEncontrados.add(resultado);
                }
            }

            if (archivosEncontrados.isEmpty()) {
                System.err.println("La palabra no fue encontrada en ningún archivo.");
                return new ArrayList<>();
            }

            String baseDir = new File(getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).getParent();
            Path outputDir = Paths.get(baseDir, "output", "BuscarPalabra");
            Files.createDirectories(outputDir);

            String timestamp = String.valueOf(Instant.now().toEpochMilli());
            String nombreReporte = "reporte_" + palabraABuscar + "_" + timestamp + ".txt";
            Path rutaReporte = outputDir.resolve(nombreReporte);

            Files.write(rutaReporte, archivosEncontrados, StandardCharsets.UTF_8);
            System.err.println("\n✅ Reporte de búsqueda generado en: " + rutaReporte);

            return List.of(rutaReporte.toAbsolutePath().toString());

        } catch (Exception e) {
            System.err.println("Error durante la ejecución de la búsqueda: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            executor.shutdown();
        }
    }

    private boolean esUtf8Valido(Path rutaArchivo) {
        try {
            byte[] bytes = Files.readAllBytes(rutaArchivo);
            StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private String buscarEnArchivo(Path rutaArchivo) {
        try {
            if (Files.lines(rutaArchivo).anyMatch(linea -> linea.contains(this.palabraABuscar))) {
                System.err.println("-> Encontrada en: " + rutaArchivo.getFileName());
                return rutaArchivo.toAbsolutePath().toString();
            }
        } catch (IOException e) {
            System.err.println("Error al realizar la busqueda, DETALLES: " + e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: java -jar ... <ruta_directorio> \"<palabra_a_buscar>\"");
            System.exit(1);
        }
        String rutaDirectorio = args[0];
        String palabra = args[1];

        BuscarPalabraEnArchivoTexto filtro = new BuscarPalabraEnArchivoTexto(palabra);
        List<String> salida = filtro.execute(rutaDirectorio);

        if (!salida.isEmpty()) {
            System.err.println("\nBúsqueda finalizada. El reporte se encuentra en:");
            salida.forEach(System.out::println);
        }
    }
}