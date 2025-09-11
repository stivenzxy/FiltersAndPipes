package App;

import CargarArchivoFilter.CargarArchivoDeTexto;
import ConvertirBase64ABinarioFilter.ConvertirArchivoBase64ABinario;
import ConvertirBinarioABase64Filter.ConvertirArchivoBinarioABase64;
import ConvertirTextoABinarioFilter.ConvertirArchivoTextoABinario;
import EncriptarTextoSHA256Filter.EncriptarArchivoTextoSHA256;
import Pipe.Tuberia;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- Ejecutando Pipeline de Procesamiento de Texto ---");

        CargarArchivoDeTexto filtroCargar  = new CargarArchivoDeTexto();
        ConvertirArchivoTextoABinario filtroTextoABinario = new ConvertirArchivoTextoABinario();
        EncriptarArchivoTextoSHA256 filtroHash = new EncriptarArchivoTextoSHA256();

        Tuberia pipelineDeTexto = new Tuberia();
        pipelineDeTexto.conectar(filtroCargar)
                .conectar(filtroTextoABinario)
                .conectar(filtroHash);

        String archivoDeEntrada = "D:/MainPrueba.java";

        List<String> resultadoFinalTexto = pipelineDeTexto.ejecutarFlujo(archivoDeEntrada);

        if (!resultadoFinalTexto.isEmpty()) {
            System.out.println("\nEl Pipeline de texto finalizó. El resultado es la ruta al archivo de hash:");
            resultadoFinalTexto.forEach(System.out::println);
        } else {
            System.out.println("\nEl Pipeline de texto falló.");
        }

        System.out.println("\n\n--- Ejecutando Pipeline de Codificación/Decodificación Binaria ---");

        ConvertirArchivoBinarioABase64 filtroEncodeB64 = new ConvertirArchivoBinarioABase64();
        ConvertirArchivoBase64ABinario filtroDecodeB64 = new ConvertirArchivoBase64ABinario();

        Tuberia pipelineBinario = new Tuberia();
        pipelineBinario.conectar(filtroEncodeB64)
                .conectar(filtroDecodeB64);

        String archivoBinarioEntrada = "D:/Imagenes/Naruto.jpeg";

        List<String> resultadoFinalBinario = pipelineBinario.ejecutarFlujo(archivoBinarioEntrada);

        if (!resultadoFinalBinario.isEmpty()) {
            System.out.println("\nEl Pipeline binario finalizó. El resultado es la ruta al archivo restaurado:");
            resultadoFinalBinario.forEach(System.out::println);
        } else {
            System.out.println("\nEl Pipeline binario falló.");
        }
    }
}