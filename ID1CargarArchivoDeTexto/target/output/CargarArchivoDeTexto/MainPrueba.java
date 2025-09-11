package com.ejemplo.prueba;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Esta es una clase de prueba para la arquitectura de Filtros y Tuberías.
 * Contiene varios elementos (comentarios, código, strings) para verificar
 * el correcto procesamiento de un archivo de texto.
 * Creado el: 11/09/2025
 */
public class ArchivoDePrueba {

    private static final String MENSAJE_INICIAL = "Iniciando proceso de prueba...";

    // El método principal que inicia la ejecución.
    public static void main(String[] args) {
        System.out.println(MENSAJE_INICIAL);

        List<String> componentes = new ArrayList<>();
        componentes.add("ID1-Cargador");
        componentes.add("ID2-ConvertidorTexto");
        componentes.add("ID3-Procesador");

        // Un bucle simple para procesar los componentes.
        for (int i = 0; i < componentes.size(); i++) {
            // El formato de salida incluye números y tabulaciones: \t
            System.out.printf("Procesando componente #%d: %s\n", i + 1, componentes.get(i));
        }

        if (componentes.isEmpty()) {
            System.out.println("No hay componentes que procesar.");
        } else {
            System.out.println("\nProceso finalizado con éxito.");
        }
    }
}