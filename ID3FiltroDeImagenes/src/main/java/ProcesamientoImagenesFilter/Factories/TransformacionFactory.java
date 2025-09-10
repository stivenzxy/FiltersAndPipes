package ProcesamientoImagenesFilter.Factories;

import ProcesamientoImagenesFilter.Enums.PerfilFiltro;
import ProcesamientoImagenesFilter.Interfaces.Transformacion;
import ProcesamientoImagenesFilter.Transformaciones.*;

import java.util.List;

public class TransformacionFactory {
    public static List<Transformacion> getTransformations(PerfilFiltro perfil) {
        return switch (perfil) {
            case SOLO_COLOR -> List.of(
                    new EscalaGrises(),
                    new AjusteBrillo()
            );
            case SOLO_ROTACION -> List.of(
                    new Rotacion45(),
                    new Rotacion90(),
                    new Rotacion180()
            );
            default -> List.of(
                    new EscalaGrises(),
                    new ReducirSize(),
                    new AjusteBrillo(),
                    new Rotacion45(),
                    new Rotacion90(),
                    new Rotacion180()
            );
        };
    }
}