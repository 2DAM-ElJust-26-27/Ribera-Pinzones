package org.connectantribera.importador_dades;

import org.connectantribera.infra.ConnexioBD;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** entitats.xml  ->  entitats + contactes + horaris */
public class ImportEntitats {

    public static void importar(Path archivo) throws IOException, SQLException {

        Document doc;

        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            doc = builder.parse(archivo.toFile());
        } catch (Exception e) {
            throw new IOException("Error leyendo el XML: " + e.getMessage(), e);
        }

        try (Connection con = ConnexioBD.desDeEntornLocal().obrir();
             PreparedStatement insertarEntitat = con.prepareStatement("""
                     INSERT INTO entitats (codi, nom, forma_juridica_codi, sector,
                                           adreca, territori_codi, codi_postal)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     ON CONFLICT (codi) DO UPDATE SET
                         nom = EXCLUDED.nom,
                         forma_juridica_codi = EXCLUDED.forma_juridica_codi,
                         sector = EXCLUDED.sector,
                         adreca = EXCLUDED.adreca,
                         territori_codi = EXCLUDED.territori_codi,
                         codi_postal = EXCLUDED.codi_postal
                     """)) {

            con.setAutoCommit(false);

            try {
                int contador = 0;

                for (Element entidad : Util.hijos(doc.getDocumentElement(), "entitat")) {

                    String codi = entidad.getAttribute("codi");

                    insertarEntitat.setString(1, codi);
                    insertarEntitat.setString(2, Util.texto(entidad, "nom"));
                    insertarEntitat.setString(3, Util.texto(entidad, "forma_juridica_codi"));
                    insertarEntitat.setString(4, Util.texto(entidad, "sector"));
                    insertarEntitat.setString(5, Util.texto(entidad, "adreca"));
                    insertarEntitat.setString(6, Util.texto(entidad, "municipi_codi"));
                    insertarEntitat.setString(7, Util.texto(entidad, "codi_postal"));
                    insertarEntitat.executeUpdate();

                    // Contactos
                    for (Element contacto : Util.hijos(
                            Util.hijo(entidad, "contactes"), "contacte")) {

                        Util.insertarContacte(con, "entitat_codi", codi,
                                Util.texto(contacto, "tipus"),
                                Util.texto(contacto, "valor"));
                    }

                    // Horarios
                    for (Element horario : Util.hijos(
                            Util.hijo(entidad, "horaris"), "horari")) {

                        Util.insertarHorari(con, "entitat_codi", codi,
                                Util.texto(horario, "tipus"),
                                Util.texto(horario, "descripcio"),
                                Util.texto(horario, "zona_horaria"),
                                Util.texto(horario, "vigent_des_de"),
                                Util.texto(horario, "vigent_fins_a"));
                    }

                    contador++;
                }

                con.commit();
                System.out.println("Entidades importadas: " + contador);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
