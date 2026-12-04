package org.connectantribera.importador_dades;

import org.connectantribera.infra.ConnexioBD;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * serveis.json  ->  serveis + serveis_collectius + contactes + horaris
 *                   + prestacions + prestacions_centres
 */
public class ImportServeis {

    public static void importar(Path archivo) throws IOException, SQLException {

        JsonNode serveis = new ObjectMapper().readTree(archivo.toFile());

        try (Connection con = ConnexioBD.desDeEntornLocal().obrir();

             PreparedStatement insertarServei = con.prepareStatement("""
                     INSERT INTO serveis (codi, nom, descripcio, modalitat_codi,
                                          via_acces, cobertura, imatge, observacions)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                     ON CONFLICT (codi) DO UPDATE SET
                         nom = EXCLUDED.nom,
                         descripcio = EXCLUDED.descripcio,
                         modalitat_codi = EXCLUDED.modalitat_codi,
                         via_acces = EXCLUDED.via_acces,
                         cobertura = EXCLUDED.cobertura,
                         imatge = EXCLUDED.imatge,
                         observacions = EXCLUDED.observacions
                     """);

             PreparedStatement insertarCollectiu = con.prepareStatement("""
                     INSERT INTO serveis_collectius (servei_codi, collectiu_codi)
                     VALUES (?, ?)
                     ON CONFLICT DO NOTHING
                     """);

             // Si la prestación ya existe, devuelve su codi sin duplicarla
             PreparedStatement insertarPrestacio = con.prepareStatement("""
                     INSERT INTO prestacions (servei_codi, entitat_codi)
                     VALUES (?, ?)
                     ON CONFLICT (servei_codi, entitat_codi)
                     DO UPDATE SET servei_codi = EXCLUDED.servei_codi
                     RETURNING codi
                     """);

             PreparedStatement insertarPrestacioCentre = con.prepareStatement("""
                     INSERT INTO prestacions_centres (prestacio_codi, centre_codi)
                     VALUES (?, ?)
                     ON CONFLICT DO NOTHING
                     """)) {

            con.setAutoCommit(false);

            try {
                int contador = 0;

                for (JsonNode servei : serveis) {

                    String codi = Util.texto(servei, "codi");

                    insertarServei.setString(1, codi);
                    insertarServei.setString(2, Util.texto(servei, "nom"));
                    insertarServei.setString(3, Util.texto(servei, "descripcio"));
                    insertarServei.setString(4, Util.texto(servei, "modalitat_codi"));
                    insertarServei.setString(5, Util.texto(servei, "via_acces"));
                    insertarServei.setString(6, Util.texto(servei, "cobertura"));
                    insertarServei.setString(7, Util.texto(servei, "imatge"));
                    insertarServei.setString(8, Util.texto(servei, "observacions"));
                    insertarServei.executeUpdate();

                    // Colectivos (relación N:M)
                    for (JsonNode collectiu : servei.path("collectius")) {

                        insertarCollectiu.setString(1, codi);
                        insertarCollectiu.setString(2, collectiu.asString());
                        insertarCollectiu.executeUpdate();
                    }

                    // Contactos
                    for (JsonNode contacto : servei.path("contactes")) {

                        Util.insertarContacte(con, "servei_codi", codi,
                                Util.texto(contacto, "tipus"),
                                Util.texto(contacto, "valor"));
                    }

                    // Horarios
                    for (JsonNode horario : servei.path("horaris")) {

                        Util.insertarHorari(con, "servei_codi", codi,
                                Util.texto(horario, "tipus"),
                                Util.texto(horario, "descripcio"),
                                Util.texto(horario, "zona_horaria"),
                                Util.texto(horario, "vigent_des_de"),
                                Util.texto(horario, "vigent_fins_a"));
                    }

                    // Prestaciones (servicio + entidad que lo presta)
                    for (JsonNode prestacio : servei.path("prestacions")) {

                        String entitatCodi = Util.texto(prestacio, "entitat_codi");

                        if (entitatCodi == null) {
                            System.out.println("Prestación sin entidad en el servicio "
                                    + codi + ": se omite");
                            continue;
                        }

                        insertarPrestacio.setString(1, codi);
                        insertarPrestacio.setString(2, entitatCodi);

                        long prestacioCodi;

                        try (ResultSet rs = insertarPrestacio.executeQuery()) {
                            rs.next();
                            prestacioCodi = rs.getLong(1);
                        }

                        // Centros donde se ofrece esa prestación
                        for (JsonNode centre : prestacio.path("centres")) {

                            String centreCodi = Util.texto(centre, "centre_codi");

                            if (centreCodi != null) {
                                insertarPrestacioCentre.setLong(1, prestacioCodi);
                                insertarPrestacioCentre.setString(2, centreCodi);
                                insertarPrestacioCentre.executeUpdate();
                            }
                        }
                    }

                    contador++;
                }

                con.commit();
                System.out.println("Servicios importados: " + contador);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
