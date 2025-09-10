package ProcesamientoImagenesFilter.Transformaciones;

import ProcesamientoImagenesFilter.Interfaces.Transformacion;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.File;

public class AjusteBrillo implements Transformacion {
    @Override
    public void aplicar(BufferedImage original, File archivoSalida) {
        try {
            RescaleOp op = new RescaleOp(1.2f, 0, null);
            BufferedImage resultado = op.filter(original, null);
            ImageIO.write(resultado, "png", archivoSalida);
        } catch (Exception e) {
            System.err.println("Error al aplicar el filtro en la imagen: " + e.getMessage());
        }
    }
}