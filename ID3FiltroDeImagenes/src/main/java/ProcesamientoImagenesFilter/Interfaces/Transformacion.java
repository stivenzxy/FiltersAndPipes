package ProcesamientoImagenesFilter.Interfaces;

import java.awt.image.BufferedImage;
import java.io.File;

public interface Transformacion {
    void aplicar(BufferedImage original, File archivoSalida);
}

