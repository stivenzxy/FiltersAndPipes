package ProcesamientoImagenesFilter.Utils;

import javax.imageio.ImageIO;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ValidadorFormatos {
    public static final Set<String> FORMATOS_SOPORTADOS =
            new HashSet<>(Arrays.asList(ImageIO.getReaderFormatNames()));
}
