package App;

import FiltroFactory.FiltroFactory;
import Pipe.Tuberia;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Main {
    private static final Font FUENTE_BOTONES = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FUENTE_LOG = new Font("Consolas", Font.BOLD, 14);
    private static final Color COLOR_FONDO_LOG = new Color(245, 245, 245);
    private static final Border MARGEN_PANELES = BorderFactory.createEmptyBorder(10, 10, 10, 10);

    private JFrame frame;
    private JTextArea logTextArea;
    private JButton btnPipelineTexto, btnPipelineBinario, btnPipelineBusqueda, btnPipelineImagenes;

    public Main() {
        frame = new JFrame("Arquitectura de Filtros y Tuberías");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setBorder(MARGEN_PANELES);

        JPanel panelBotones = new JPanel(new GridLayout(0, 1, 10, 10));
        btnPipelineTexto = new JButton("1. Pipeline de Texto");
        btnPipelineBinario = new JButton("2. Pipeline Binario");
        btnPipelineBusqueda = new JButton("3. Pipeline de Búsqueda");
        btnPipelineImagenes = new JButton("4. Pipeline Imagenes");

        for (JButton btn : List.of(btnPipelineTexto, btnPipelineBinario, btnPipelineBusqueda, btnPipelineImagenes)) {
            btn.setFont(FUENTE_BOTONES);
            btn.setFocusPainted(false);
            panelBotones.add(btn);
        }

        panelIzquierdo.add(panelBotones, BorderLayout.NORTH);

        logTextArea = new JTextArea("Bienvenido. Selecciona un pipeline para ejecutar.\n");
        logTextArea.setEditable(false);
        logTextArea.setFont(FUENTE_LOG);
        logTextArea.setBackground(COLOR_FONDO_LOG);
        logTextArea.setBorder(MARGEN_PANELES);
        JScrollPane scrollPane = new JScrollPane(logTextArea);

        frame.getContentPane().add(panelIzquierdo, BorderLayout.WEST);
        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

        configurarAcciones();
    }

    private void configurarAcciones() {
        btnPipelineTexto.addActionListener(e -> ejecutarPipelineTexto());
        btnPipelineBinario.addActionListener(e -> ejecutarPipelineBinario());
        btnPipelineBusqueda.addActionListener(e -> ejecutarPipelineBusqueda());
        btnPipelineImagenes.addActionListener(e -> ejecutarPipelineTextoAImagenes());
    }

    private void setBotonesEnabled(boolean enabled) {
        btnPipelineTexto.setEnabled(enabled);
        btnPipelineBinario.setEnabled(enabled);
        btnPipelineBusqueda.setEnabled(enabled);
        btnPipelineImagenes.setEnabled(enabled);
    }

    private void ejecutarPipelineTexto() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.home"));
        chooser.setDialogTitle("Selecciona el archivo de texto a procesar");
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
        String archivo = chooser.getSelectedFile().getAbsolutePath();

        setBotonesEnabled(false);
        logTextArea.setText("Iniciando Pipeline de Texto sobre: " + archivo + "\n\n");

        new SwingWorker<List<String>, String>() {
            @Override
            protected List<String> doInBackground() {
                Tuberia pipeline = new Tuberia()
                        .conectar(FiltroFactory.crearCargadorDeTexto())
                        .conectar(FiltroFactory.crearConvertidorTextoABinario())
                        .conectar(FiltroFactory.crearGeneradorHashSHA256());
                return pipeline.ejecutarFlujo(archivo, this::publish);
            }
            @Override protected void process(List<String> chunks) { chunks.forEach(m -> logTextArea.append(m + "\n")); }
            @Override protected void done() {
                try {
                    mostrarResultado("\nPipeline de texto finalizó. Resultado:", get());
                } catch (Exception ex) { logTextArea.append("\nERROR: " + ex.getMessage()); }
                setBotonesEnabled(true);
            }
        }.execute();
    }

    private void ejecutarPipelineBinario() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.home"));
        chooser.setDialogTitle("Selecciona un archivo binario (imagen, pdf, etc.)");
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
        String archivo = chooser.getSelectedFile().getAbsolutePath();

        setBotonesEnabled(false);
        logTextArea.setText("Iniciando Pipeline Binario sobre: " + archivo + "\n\n");

        new SwingWorker<List<String>, String>() {
            @Override
            protected List<String> doInBackground()  {
                Tuberia pipeline = new Tuberia()
                        .conectar(FiltroFactory.crearCodificadorB64())
                        .conectar(FiltroFactory.crearDecodificadorB64());
                return pipeline.ejecutarFlujo(archivo, this::publish);
            }
            @Override protected void process(List<String> chunks) { chunks.forEach(m -> logTextArea.append(m + "\n")); }
            @Override protected void done() {
                try {
                    mostrarResultado("\nPipeline binario finalizó. Archivo restaurado en:", get());
                } catch (Exception ex) { logTextArea.append("\nERROR: " + ex.getMessage()); }
                setBotonesEnabled(true);
            }
        }.execute();
    }

    private void ejecutarPipelineBusqueda() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.home"));
        chooser.setDialogTitle("Selecciona la carpeta donde buscar");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
        String directorio = chooser.getSelectedFile().getAbsolutePath();
        String palabra = JOptionPane.showInputDialog(frame, "Introduce la palabra que deseas buscar:");
        if (palabra == null || palabra.trim().isEmpty()) return;

        setBotonesEnabled(false);
        logTextArea.setText("Iniciando Pipeline de Búsqueda en: " + directorio + "\n\n");

        new SwingWorker<List<String>, String>() {
            @Override
            protected List<String> doInBackground()  {
                Tuberia pipeline = new Tuberia().conectar(FiltroFactory.crearBuscadorDePalabra(palabra));
                return pipeline.ejecutarFlujo(directorio, this::publish);
            }
            @Override protected void process(List<String> chunks) { chunks.forEach(m -> logTextArea.append(m + "\n")); }
            @Override protected void done() {
                try {
                    mostrarResultado("\nPipeline de búsqueda finalizó. Reporte en:", get());
                } catch (Exception ex) { logTextArea.append("\nERROR: " + ex.getMessage()); }
                setBotonesEnabled(true);
            }
        }.execute();
    }

    private void ejecutarPipelineTextoAImagenes() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.home"));
        chooser.setDialogTitle("Selecciona el archivo de texto con la ruta a las imágenes");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de Texto", "txt"));
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
        String archivoDeConfiguracion = chooser.getSelectedFile().getAbsolutePath();

        setBotonesEnabled(false);
        logTextArea.setText("Iniciando Pipeline Texto -> Imágenes desde: " + archivoDeConfiguracion + "\n\n");

        new SwingWorker<List<String>, String>() {
            @Override
            protected List<String> doInBackground() {
                Tuberia pipeline = new Tuberia()
                        .conectar(FiltroFactory.crearCargadorDeTexto())
                        .conectar(FiltroFactory.crearProcesadorDeImagenes());

                return pipeline.ejecutarFlujo(archivoDeConfiguracion, this::publish);
            }

            @Override
            protected void process(List<String> chunks) {
                chunks.forEach(m -> logTextArea.append(m + "\n"));
            }

            @Override
            protected void done() {
                try {
                    mostrarResultado("\nPipeline Texto -> Imágenes finalizó. Imágenes procesadas:", get());
                } catch (Exception ex) {
                    logTextArea.append("\nERROR: " + ex.getMessage());
                }
                setBotonesEnabled(true);
            }
        }.execute();
    }

    private void mostrarResultado(String mensaje, List<String> resultado) {
        logTextArea.append(mensaje + "\n");
        if (resultado != null && !resultado.isEmpty()) {
            resultado.forEach(linea -> logTextArea.append(linea + "\n"));
        } else {
            logTextArea.append("El Pipeline falló o no produjo resultados.\n");
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("No se pudo establecer el Look and Feel del sistema.");
        }

        SwingUtilities.invokeLater(() -> new Main().frame.setVisible(true));
    }
}