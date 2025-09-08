package App;

import CargarArchivoFilter.CargarArchivoDeTexto;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        CargarArchivoDeTexto filtro = new CargarArchivoDeTexto();

        String ruta = "D:/ejemplo.txt";
        String lineas = filtro.execute(ruta);

        System.out.println("Contenido cargado desde " + ruta + ":");
        System.out.println(lineas);
    }
}