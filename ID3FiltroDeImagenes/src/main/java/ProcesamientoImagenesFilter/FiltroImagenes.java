package ProcesamientoImagenesFilter;

import Filters.Filtro;
import ProcesamientoImagenesFilter.Enums.PerfilFiltro;
import ProcesamientoImagenesFilter.Factories.TransformacionFactory;
import ProcesamientoImagenesFilter.Interfaces.Transformacion;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static ProcesamientoImagenesFilter.Utils.ValidadorFormatos.FORMATOS_SOPORTADOS;

public class FiltroImagenes implements Filtro<String, List<String>> {
    private static final List<Transformacion> TRANSFORMACIONES = TransformacionFactory
            .getTransformations(PerfilFiltro.ESTANDAR);

    @Override
    public List<String> execute(String input) {
        List<String> resultados = new ArrayList<>();

        try {
            String directorioDeImagenes;
            Path inputPath = Paths.get(input);

            if (!Files.exists(inputPath)) {
                throw new IllegalArgumentException("La ruta proporcionada no existe: " + input);
            }
            
            if (Files.isDirectory(inputPath)) {
                directorioDeImagenes = input;
                
            } else if (Files.isRegularFile(inputPath)) {
                directorioDeImagenes = Files.readString(inputPath).trim();
                
            } else {
                throw new IllegalArgumentException("La ruta no es ni un directorio ni un archivo válido: " + input);
            }

            try (ExecutorService executor = Executors.newFixedThreadPool(
                    Runtime.getRuntime().availableProcessors())) {

                File[] imagenes = getFiles(directorioDeImagenes);

                if (imagenes == null || imagenes.length == 0) {
                    System.err.println("No se encontraron imagenes en el directorio especificado: " + directorioDeImagenes);
                    return resultados;
                }

                String directorioSalida = new File(FiltroImagenes.class
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation().toURI()).getParent();

                Path outputDir = Paths.get(directorioSalida, "output", "FiltroImagenes");
                Files.createDirectories(outputDir);

                System.err.println("Generando resultados en: " + outputDir);

                List<Future<List<String>>> futures = new ArrayList<>();
                for (File img : imagenes) {
                    futures.add(executor.submit(() -> procesarImagen(img, outputDir)));
                }

                for (Future<List<String>> f : futures) {
                    resultados.addAll(f.get());
                }

                executor.shutdown();
            }
        } catch (Exception e) {
            System.err.println("Error inesperado en FiltroImagenes: " + e.getMessage());
        }
        return resultados;
    }

    private static File[] getFiles(String directorioDeImagenes) {
        File directorio = new File(directorioDeImagenes);
        if (!directorio.exists() || !directorio.isDirectory()) {
            throw new IllegalArgumentException("El directorio a procesar no existe o es incorrecto: " + directorioDeImagenes);
        }

        return directorio.listFiles((dir, name) -> {
            String ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
            return FORMATOS_SOPORTADOS.contains(ext);
        });
    }

    private List<String> procesarImagen(File archivoImagen, Path outputDir) {
        List<String> rutas = new ArrayList<>();
        try {
            String nombreHilo = Thread.currentThread().getName();
            System.err.println("[" + nombreHilo + "] ==> Procesando: " + archivoImagen.getName());

            Thread.sleep(1000);

            BufferedImage original = ImageIO.read(archivoImagen);
            String nombreBase = archivoImagen.getName().replaceFirst("[.][^.]+$", "");

            Path subDirectorio = outputDir.resolve(nombreBase);
            Files.createDirectories(subDirectorio);

            File originalSalida = subDirectorio.resolve(nombreBase + "_Original.png").toFile();
            ImageIO.write(original, "png", originalSalida);
            rutas.add(originalSalida.getAbsolutePath());

            for (Transformacion t : TRANSFORMACIONES) {
                String nombreSalida = nombreBase + "_" + t.getClass().getSimpleName() + ".png";
                File archivoSalida = subDirectorio.resolve(nombreSalida).toFile();
                t.aplicar(original, archivoSalida);
                rutas.add(archivoSalida.getAbsolutePath());
            }

        } catch (Exception e) {
            System.err.println("Error procesando " + archivoImagen.getName() + ": " + e.getMessage());
        }
        return rutas;
    }

    public static void main(String[] args) {
        try {
            String rutaCarpeta = (args.length > 0)
                    ? args[0]
                    : new java.io.BufferedReader(
                    new java.io.InputStreamReader(System.in)
            ).readLine();

            if (rutaCarpeta == null || rutaCarpeta.isBlank()) {
                System.err.println("Error: No se recibió ruta de entrada.");
                System.exit(1);
            }

            FiltroImagenes filtro = new FiltroImagenes();
            List<String> salida = filtro.execute(rutaCarpeta);

            for (String ruta : salida) {
                System.out.println(ruta);
            }
        } catch (Exception e) {
            System.err.println("Error al ejecutar FiltroImagenes: " + e.getMessage());
            System.exit(1);
        }
    }
}