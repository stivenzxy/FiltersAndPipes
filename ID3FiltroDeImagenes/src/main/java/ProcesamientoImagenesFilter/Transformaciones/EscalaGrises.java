package ProcesamientoImagenesFilter.Transformaciones;

import ProcesamientoImagenesFilter.Interfaces.Transformacion;
import net.coobird.thumbnailator.Thumbnails;

import java.awt.image.BufferedImage;
import java.io.File;

public class EscalaGrises implements Transformacion {
    @Override
    public void aplicar(BufferedImage original, File archivoSalida) {
        try {
            Thumbnails.of(original)
                    .size(original.getWidth(), original.getHeight())
                    .outputFormat("png")
                    .imageType(BufferedImage.TYPE_BYTE_GRAY)
                    .toFile(archivoSalida);
        } catch (Exception e) {
            System.err.println("Error al aplicar el filtro en la imagen: " + e.getMessage());
        }
    }
}