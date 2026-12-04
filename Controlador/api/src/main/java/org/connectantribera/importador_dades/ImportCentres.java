package org.connectantribera.importador_dades;

import org.connectantribera.infra.ConnexioBD;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** centres.json  ->  centres + contactes + horaris */
public class ImportCentres {

    public static void importar(Path archivo) throws IOException, SQLException {

        JsonNode centros = new ObjectMapper().readTree(archivo.toFile());

        try (Connection con = ConnexioBD.desDeEntornLocal().obrir();
             PreparedStatement insertarCentre = con.prepareStatement("""
                     INSERT INTO centres (codi, nom, tipus_centre_codi, titular_codi,
                                          gestor_codi, adreca, territori_codi,
                                          codi_postal, latitud, longitud,
                                          precisio_punt, imatge)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                     ON CONFLICT (codi) DO UPDATE SET
                         nom = EXCLUDED.nom,
                         tipus_centre_codi = EXCLUDED.tipus_centre_codi,
                         titular_codi = EXCLUDED.titular_codi,
                         gestor_codi = EXCLUDED.gestor_codi,
                         adreca = EXCLUDED.adreca,
                         territori_codi = EXCLUDED.territori_codi,
                         codi_postal = EXCLUDED.codi_postal,
                         latitud = EXCLUDED.latitud,
                         longitud = EXCLUDED.longitud,
                         precisio_punt = EXCLUDED.precisio_punt,
                         imatge = EXCLUDED.imatge
                     """)) {

            con.setAutoCommit(false);

            try {
                int contador = 0;

                for (JsonNode centro : centros) {

                    String codi = Util.texto(centro, "codi");

                    insertarCentre.setString(1, codi);
                    insertarCentre.setString(2, Util.texto(centro, "nom"));
                    insertarCentre.setString(3, Util.texto(centro, "tipus_centre_codi"));
                    insertarCentre.setString(4, Util.texto(centro, "titular_codi"));
                    insertarCentre.setString(5, Util.texto(centro, "gestor_codi"));
                    insertarCentre.setString(6, Util.texto(centro, "adreca"));
                    insertarCentre.setString(7, Util.texto(centro, "municipi_codi"));
                    insertarCentre.setString(8, Util.texto(centro, "codi_postal"));
                    Util.ponerDouble(insertarCentre, 9, centro, "latitud");
                    Util.ponerDouble(insertarCentre, 10, centro, "longitud");
                    insertarCentre.setString(11, Util.texto(centro, "precisio_punt"));
                    insertarCentre.setString(12, Util.texto(centro, "imatge"));
                    insertarCentre.executeUpdate();

                    // Contactos
                    for (JsonNode contacto : centro.path("contactes")) {

                        Util.insertarContacte(con, "centre_codi", codi,
                                Util.texto(contacto, "tipus"),
                                Util.texto(contacto, "valor"));
                    }

                    // Horarios
                    for (JsonNode horario : centro.path("horaris")) {

                        Util.insertarHorari(con, "centre_codi", codi,
                                Util.texto(horario, "tipus"),
                                Util.texto(horario, "descripcio"),
                                Util.texto(horario, "zona_horaria"),
                                Util.texto(horario, "vigent_des_de"),
                                Util.texto(horario, "vigent_fins_a"));
                    }

                    contador++;
                }

                con.commit();
                System.out.println("Centros importados: " + contador);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
