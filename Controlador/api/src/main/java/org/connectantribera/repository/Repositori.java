package org.connectantribera.repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.connectantribera.model.Recurs;

public final class Repositori {

    // Dentro de Repositori
    public List<Recurs> llistarRecursos(Connection connexio) throws SQLException {
        String sql = """
            SELECT 'centre' AS tipus, codi, nom,
                COALESCE(adreca, '') AS detall
            FROM ribera.centres

            UNION ALL

            SELECT 'entitat' AS tipus, codi, nom,
                COALESCE(adreca, '') AS detall
            FROM ribera.entitats

            UNION ALL

            SELECT 'servei' AS tipus, codi, nom,
                COALESCE(descripcio, '') AS detall
            FROM ribera.serveis

            UNION ALL

            SELECT 'municipi' AS tipus, codi, nom,
                comarca_codi AS detall
            FROM ribera.territori

            ORDER BY tipus, nom
            """;

        List<Recurs> recursos = new ArrayList<>();

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
            ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) {
                recursos.add(new Recurs(
                    resultat.getString("tipus"),
                    resultat.getString("codi"),
                    resultat.getString("nom"),
                    resultat.getString("detall")
                ));
            }
        }

        return recursos;
    }
}
