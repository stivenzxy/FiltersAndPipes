package App;

import CargarArchivoFilter.CargarArchivoDeTexto;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        CargarArchivoDeTexto filtro = new CargarArchivoDeTexto();

        String ruta = "D:/ejemplo.txt";
        List<String> lineas = filtro.execute("D:/ejemplo.txt");

        for (String linea : lineas) {
            System.out.println(linea);
        }

        System.out.println("Contenido cargado desde " + ruta + ":");
        System.out.println(lineas);
    }
}