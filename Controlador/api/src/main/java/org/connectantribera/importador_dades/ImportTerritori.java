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

/** territori.csv  ->  comarques + territori (municipios) */
public class ImportTerritori {

    public static void importar(Path archivo) throws IOException, SQLException {

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();

        try (Connection con = ConnexioBD.desDeEntornLocal().obrir();
             Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
             CSVParser csv = formato.parse(lector);
             PreparedStatement comarca = con.prepareStatement("""
                     INSERT INTO comarques (codi, nom) VALUES (?, ?)
                     ON CONFLICT (codi) DO UPDATE SET nom = EXCLUDED.nom
                     """);
             PreparedStatement territori = con.prepareStatement("""
                     INSERT INTO territori (codi, nom, comarca_codi) VALUES (?, ?, ?)
                     ON CONFLICT (codi) DO UPDATE
                     SET nom = EXCLUDED.nom, comarca_codi = EXCLUDED.comarca_codi
                     """)) {

            con.setAutoCommit(false);

            try {
                int contador = 0;

                for (CSVRecord registro : csv) {

                    // 1. La comarca primero (el municipio depende de ella)
                    comarca.setString(1, registro.get("comarca_codi"));
                    comarca.setString(2, registro.get("comarca_nom"));
                    comarca.executeUpdate();

                    // 2. El municipio
                    territori.setString(1, registro.get("codi"));
                    territori.setString(2, registro.get("nom"));
                    territori.setString(3, registro.get("comarca_codi"));
                    territori.executeUpdate();

                    contador++;
                }

                con.commit();
                System.out.println("Municipios importados: " + contador);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
