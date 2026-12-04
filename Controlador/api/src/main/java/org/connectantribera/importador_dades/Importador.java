package org.connectantribera.importador_dades;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

public class Importador {

    @FunctionalInterface
    private interface ImportadorFitxer {
        void importar(Path archivo) throws IOException, SQLException;
    }

    // ORDEN DE CARGA: importa cada fichero después de aquellos de los que depende
    //   catalegs, territori -> entitats -> centres -> serveis
    
    private static final Map<String, ImportadorFitxer> IMPORTADORES = new LinkedHashMap<>();

    static {
        IMPORTADORES.put("catalegs", ImportCatalegs::importar);
        IMPORTADORES.put("territori", ImportTerritori::importar);
        IMPORTADORES.put("entitats", ImportEntitats::importar);
        IMPORTADORES.put("centres", ImportCentres::importar);
        IMPORTADORES.put("serveis", ImportServeis::importar);
    }

    public static void main(String[] args) {

        Path ruta = Path.of("Controlador","dades");

        // Comprobar que existe la carpeta
        if (!Files.isDirectory(ruta)) {
            System.out.println("No se encuentra la carpeta: " + ruta.toAbsolutePath());
            return;
        }

        // Archivos de la carpeta, indexados por nombre sin extensión
        Map<String, Path> archivos = new TreeMap<>();

        try (Stream<Path> lista = Files.list(ruta)) {
            lista.filter(Files::isRegularFile)
                    .forEach(a -> archivos.put(
                            obtenerNombreA(a.getFileName().toString()), a));

        } catch (IOException e) {
            System.out.println("Error al acceder a la carpeta: " + e.getMessage());
            return;
        }

        // Importar en el orden definido (no en orden alfabético)
        for (Map.Entry<String, ImportadorFitxer> paso : IMPORTADORES.entrySet()) {

            String nombre = paso.getKey();
            Path archivo = archivos.remove(nombre);

            if (archivo == null) {
                System.out.println("Falta el archivo: " + nombre);
                continue;
            }

            try {
                paso.getValue().importar(archivo);

            } catch (IOException | SQLException e) {
                // Los siguientes ficheros dependen de este: se detiene la carga
                System.out.println("Error procesando " + archivo.getFileName()
                        + ": " + e.getMessage());
                System.out.println("Importación detenida.");
                System.exit(1);
            }
        }

        // Lo que sobra en la carpeta no se importa
        archivos.values().forEach(a ->
                System.out.println("Ignorado: " + a.getFileName()));
    }

    // Obtener el nombre del archivo sin extensión
    private static String obtenerNombreA(String archivo) {

        int divisor = archivo.lastIndexOf('.');

        if (divisor != -1) {
            return archivo.substring(0, divisor).toLowerCase();
        }
        return archivo.toLowerCase();
    }
}
