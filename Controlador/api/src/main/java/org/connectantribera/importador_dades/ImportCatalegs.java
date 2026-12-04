package org.connectantribera.importador_dades;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.connectantribera.infra.ConnexioBD;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** catalegs.csv  ->  formes_juridiques, tipus_centre, collectius */
public class ImportCatalegs {

    private static String sql(String tabla) {
        return "INSERT INTO " + tabla + " (codi, nom) VALUES (?, ?) "
                + "ON CONFLICT (codi) DO UPDATE SET nom = EXCLUDED.nom";
    }

    public static void importar(Path archivo) throws IOException, SQLException {

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();

        try (Connection con = ConnexioBD.desDeEntornLocal().obrir();
             Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
             CSVParser csv = formato.parse(lector);
             PreparedStatement forma = con.prepareStatement(sql("formes_juridiques"));
             PreparedStatement centre = con.prepareStatement(sql("tipus_centre"));
             PreparedStatement collectiu = con.prepareStatement(sql("collectius"))) {

            con.setAutoCommit(false);

            try {
                int contador = 0;

                for (CSVRecord registro : csv) {

                    PreparedStatement ps;

                    switch (registro.get("tipus")) {
                        case "forma_juridica" -> ps = forma;
                        case "tipus_centre" -> ps = centre;
                        case "collectiu" -> ps = collectiu;
                        default -> {
                            System.out.println("Tipo no reconocido: "
                                    + registro.get("tipus"));
                            continue;
                        }
                    }

                    ps.setString(1, registro.get("codi"));
                    ps.setString(2, registro.get("nom"));
                    ps.executeUpdate();
                    contador++;
                }

                con.commit();
                System.out.println("Catálogos importados: " + contador);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
