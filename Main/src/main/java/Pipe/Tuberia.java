package Pipe;

import Filters.Filtro;

import java.util.ArrayList;
import java.util.List;

public class Tuberia {
    private final List<Filtro<String, List<String>>> filtros = new ArrayList<>();

    public Tuberia conectar(Filtro<String, List<String>> filtro) {
        this.filtros.add(filtro);
        return this;
    }

    public List<String> ejecutarFlujo(String inputInicial) {
        String entradaFiltro = inputInicial;
        List<String> salidaFiltro = new ArrayList<>();

        for (Filtro<String, List<String>> filtro : filtros) {
            System.out.println(">> Procesando Filtro: " + filtro.getClass().getSimpleName());

            salidaFiltro = filtro.execute(entradaFiltro);

            if (salidaFiltro == null || salidaFiltro.isEmpty()) {
                System.err.println("! El filtro " + filtro.getClass().getSimpleName() + " no se ejecutó de manera correcta");
                return new ArrayList<>();
            }

            entradaFiltro = salidaFiltro.getFirst();
        }

        System.err.println(">> Tubería finalizada exitosamente.");
        return salidaFiltro;
    }
}
