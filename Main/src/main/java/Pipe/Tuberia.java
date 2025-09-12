package Pipe;

import Filters.Filtro;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Tuberia {
    private final List<Filtro<String, List<String>>> filtros = new ArrayList<>();

    public Tuberia conectar(Filtro<String, List<String>> filtro) {
        this.filtros.add(filtro);
        return this;
    }

    public List<String> ejecutarFlujo(String inputInicial, Consumer<String> logger) {
        String entradaParaElFiltro = inputInicial;
        List<String> salidaDelFiltro = new ArrayList<>();

        for (int i = 0; i < this.filtros.size(); i++) {
            Filtro<String, List<String>> filtroActual = this.filtros.get(i);

            // --- CAMBIO: Usa el logger en lugar de System.err ---
            logger.accept(">> Ejecutando filtro: " + filtroActual.getClass().getSimpleName());

            salidaDelFiltro = filtroActual.execute(entradaParaElFiltro);

            if (salidaDelFiltro == null || salidaDelFiltro.isEmpty()) {
                logger.accept("!! Filtro " + filtroActual.getClass().getSimpleName() + " no produjo resultados. Tubería detenida.");
                return new ArrayList<>();
            }

            // Reporta la salida de este filtro
            logger.accept("   -> Salida: " + salidaDelFiltro.get(0));

            // Prepara la entrada para el siguiente
            if (i < filtros.size() - 1) { // Si no es el último filtro
                entradaParaElFiltro = salidaDelFiltro.get(0);
            }
        }

        logger.accept(">> Tubería finalizada exitosamente.");
        return salidaDelFiltro;
    }
}
