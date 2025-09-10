package ProcesamientoImagenesFilter.Transformaciones;

import ProcesamientoImagenesFilter.Interfaces.Transformacion;
import net.coobird.thumbnailator.Thumbnails;

import java.awt.image.BufferedImage;
import java.io.File;

public class Rotacion180 implements Transformacion {
    @Override
    public void aplicar(BufferedImage original, File archivoSalida) {
        try {
            Thumbnails.of(original)
                    .scale(1)
                    .rotate(180)
                    .outputFormat("png")
                    .toFile(archivoSalida);
        } catch (Exception e) {
            System.err.println("Error al aplicar el filtro en la imagen: " + e.getMessage());
        }
    }
}