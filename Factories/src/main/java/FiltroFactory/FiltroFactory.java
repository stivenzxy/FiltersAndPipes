package FiltroFactory;

import BuscarPalabraEnArchivoTextoFilter.BuscarPalabraEnArchivoTexto;
import CargarArchivoFilter.CargarArchivoDeTexto;
import ConvertirBase64ABinarioFilter.ConvertirArchivoBase64ABinario;
import ConvertirBinarioABase64Filter.ConvertirArchivoBinarioABase64;
import ConvertirTextoABinarioFilter.ConvertirArchivoTextoABinario;
import EncriptarTextoSHA256Filter.EncriptarArchivoTextoSHA256;
import FrecuenciaPalabrasFilter.ListarPalabrasFrecuenciaDeOcurrencia;
import ProcesamientoImagenesFilter.FiltroImagenes;

public class FiltroFactory {
    private FiltroFactory() {}

    public static CargarArchivoDeTexto crearCargadorDeTexto() {
        return new CargarArchivoDeTexto();
    }

    public static ConvertirArchivoTextoABinario crearConvertidorTextoABinario() {
        return new ConvertirArchivoTextoABinario();
    }

    public static FiltroImagenes crearProcesadorDeImagenes() {
        return new FiltroImagenes();
    }

    public static EncriptarArchivoTextoSHA256 crearGeneradorHashSHA256() {
        return new EncriptarArchivoTextoSHA256();
    }

    public static ConvertirArchivoBinarioABase64 crearCodificadorB64() {
        return new ConvertirArchivoBinarioABase64();
    }

    public static ConvertirArchivoBase64ABinario crearDecodificadorB64() {
        return new ConvertirArchivoBase64ABinario();
    }

    public static BuscarPalabraEnArchivoTexto crearBuscadorDePalabra(String palabra) {
        return new BuscarPalabraEnArchivoTexto(palabra);
    }

    public static ListarPalabrasFrecuenciaDeOcurrencia crearBuscadorDeOcurrencia(String palabra) {
        return new ListarPalabrasFrecuenciaDeOcurrencia();
    }
}