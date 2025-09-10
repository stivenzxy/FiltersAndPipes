package ConvertirBinarioABase64Filter;

import Filters.Filtro;
import org.apache.commons.codec.binary.Base64;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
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
            Path binPath = Paths.get(archivoBinario);
            if (!Files.exists(binPath)) {
                throw new FileNotFoundException("No existe: " + binPath);
            }

            String contenido = Files.readString(binPath, StandardCharsets.UTF_8);
            String[] tokens = contenido.trim().split("\\s+");

            byte[] bytes = new byte[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                bytes[i] = (byte) Integer.parseInt(tokens[i], 2);
            }

            String base64 = Base64.encodeBase64String(bytes);

            String baseDir = new File(
                    ConvertirArchivoBinarioABase64.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();
            Path outputDir = Paths.get(baseDir, "output", "ConvertirBinarioABase64");
            Files.createDirectories(outputDir);

            Path archivoB64 = outputDir.resolve(binPath.getFileName().toString().replace(".bin", ".b64"));
            Files.writeString(archivoB64, base64, StandardCharsets.UTF_8);

            resultados.add(archivoB64.toString());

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

            ConvertirArchivoBinarioABase64 filtro = new ConvertirArchivoBinarioABase64();
            List<String> salida = filtro.execute(ruta);

            salida.forEach(System.out::println);

        } catch (Exception ex) {
            System.err.println("Error en ConvertirBinarioABase64: " + ex.getMessage());
            System.exit(1);
        }
    }
}
