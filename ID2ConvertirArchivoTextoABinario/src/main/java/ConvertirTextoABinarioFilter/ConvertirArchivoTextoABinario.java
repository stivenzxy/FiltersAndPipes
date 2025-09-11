package ConvertirTextoABinarioFilter;

import Filters.Filtro;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ConvertirArchivoTextoABinario implements Filtro<String, List<String>> {
    @Override
    public List<String> execute(String rutaArchivoOriginal) {
        try {
            Path pathOriginal = Paths.get(rutaArchivoOriginal);
            if (!Files.exists(pathOriginal)) {
                System.err.println("Error: El archivo no existe: " + rutaArchivoOriginal);
                return new ArrayList<>();
            }

            List<String> lines = Files.readAllLines(pathOriginal, StandardCharsets.UTF_8);
            String nombreArchivo = pathOriginal.getFileName().toString();

            return convertLines(lines, nombreArchivo);

        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<String> convertLines(List<String> lines, String nombreArchivoOriginal) {
        List<String> resultados = new ArrayList<>();
        try {
            String baseDir = new File(
                    ConvertirArchivoTextoABinario.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();
            Path outputDir = Paths.get(baseDir, "output", "ConvertirTextoABinario");
            Files.createDirectories(outputDir);

            String nombreBase = nombreArchivoOriginal;
            int dotIndex = nombreArchivoOriginal.lastIndexOf('.');
            if (dotIndex != -1) {
                nombreBase = nombreArchivoOriginal.substring(0, dotIndex);
            }

            String timestamp = String.valueOf(Instant.now().toEpochMilli());
            Path out = outputDir.resolve(nombreBase + "_" + timestamp + ".bin");

            try (BufferedWriter writer = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
                for (String linea : lines) {
                    writeLineAsBinary(linea, writer);
                    writer.newLine();
                }
            }

            resultados.add(out.toAbsolutePath().toString());
        } catch (Exception e) {
            System.err.println("Error convirtiendo texto a binario: " + e.getMessage());
        }
        return resultados;
    }

    private void writeLineAsBinary(String linea, BufferedWriter writer) throws IOException {
        byte[] bytes = linea.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("%8s", Integer.toBinaryString(bytes[i] & 0xFF)).replace(' ', '0'));
            if (i < bytes.length - 1) sb.append(" ");
        }
        writer.write(sb.toString());
    }

    public static void main(String[] args) {
        try {
            String ruta = (args.length > 0)
                    ? args[0]
                    : new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();

            if (ruta == null || ruta.trim().isEmpty()) {
                System.err.println("No se proporcionó una ruta.");
                System.exit(1);
            }

            ConvertirArchivoTextoABinario filtro = new ConvertirArchivoTextoABinario();
            List<String> salida = filtro.execute(ruta);

            if (!salida.isEmpty()) {
                salida.forEach(System.out::println);
            } else {
                System.err.println("\nLa conversión falló.");
            }

        } catch (Exception ex) {
            System.err.println("Error en la ejecución: " + ex.getMessage());
            System.exit(1);
        }
    }
}