package EncriptarTextoSHA256Filter;

import Filters.Filtro;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class EncriptarArchivoTextoSHA256 implements Filtro<String, List<String>> {
    @Override
    public List<String> execute(String rutaArchivo) {
        List<String> resultados = new ArrayList<>();
        try {
            Path pathEntrada = Paths.get(rutaArchivo);
            if (!Files.exists(pathEntrada)) {
                System.err.println("Error: El archivo no existe: " + pathEntrada);
                return resultados;
            }

            String hashHex;
            try (FileInputStream fis = new FileInputStream(pathEntrada.toFile())) {
                hashHex = DigestUtils.sha256Hex(fis);
            }
            String baseDir = new File(
                    EncriptarArchivoTextoSHA256.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();
            Path outputDir = Paths.get(baseDir, "output", "GenerarHashSHA256");
            Files.createDirectories(outputDir);

            String nombreOriginal = pathEntrada.getFileName().toString();
            Path pathSalida = outputDir.resolve(nombreOriginal + ".sha256");

            Files.writeString(pathSalida, hashHex, StandardCharsets.UTF_8);
            resultados.add(pathSalida.toAbsolutePath().toString());

        } catch (Exception e) {
            System.err.println("Error al generar el hash SHA-256: " + e.getMessage());
        }
        return resultados;
    }

    public static void main(String[] args) {
        try {
            String ruta = (args.length > 0)
                    ? args[0]
                    : new BufferedReader(new InputStreamReader(System.in)).readLine();

            if (ruta == null || ruta.trim().isEmpty()) {
                System.err.println("No se proporcionó una ruta.");
                System.exit(1);
            }

            EncriptarArchivoTextoSHA256 filtro = new EncriptarArchivoTextoSHA256();
            List<String> salida = filtro.execute(ruta);

            if (!salida.isEmpty()) {
                salida.forEach(System.out::println);
            } else {
                System.err.println("\nError al generar el hash.");
            }
        } catch (Exception ex) {
            System.err.println("Error fatal en la ejecución: " + ex.getMessage());
            System.exit(1);
        }
    }
}
