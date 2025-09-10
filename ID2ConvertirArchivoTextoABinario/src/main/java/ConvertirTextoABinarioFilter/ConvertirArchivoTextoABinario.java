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
    public List<String> execute(String contenidoTexto) {
        return convertLines(List.of(contenidoTexto));
    }

    public List<String> convertLines(List<String> lines) {
        List<String> resultados = new ArrayList<>();
        try {
            String baseDir = new File(
                    ConvertirArchivoTextoABinario.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()
            ).getParent();
            Path outputDir = Paths.get(baseDir, "output", "ConvertirTextoABinario");
            Files.createDirectories(outputDir);

            String timestamp = String.valueOf(Instant.now().toEpochMilli());
            Path out = outputDir.resolve("texto_" + timestamp + ".bin");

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
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            List<String> stdinLines = new ArrayList<>();
            String l;
            while ((l = br.readLine()) != null) {
                stdinLines.add(l);
            }

            ConvertirArchivoTextoABinario filtro = new ConvertirArchivoTextoABinario();
            List<String> salida = filtro.convertLines(stdinLines);

            for (String s : salida) {
                System.out.println(s);
            }

        } catch (Exception ex) {
            System.err.println("Error en ConvertirArchivoTextoABinario: " + ex.getMessage());
            System.exit(1);
        }
    }
}