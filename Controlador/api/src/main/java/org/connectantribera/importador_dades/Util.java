package org.connectantribera.importador_dades;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import tools.jackson.databind.JsonNode;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidades compartidas por los importadores:
 * lectura de JSON/XML y alta de contactos y horarios.
 */
final class Util {

    private static final String ZONA_POR_DEFECTO = "Europe/Madrid";

    private Util() {}

    // ---------------------------------------------------------------
    // JSON
    // ---------------------------------------------------------------

    /** Texto de un campo JSON. Devuelve null si falta, es null o está vacío. */
    static String texto(JsonNode nodo, String campo) {

        JsonNode valor = nodo.get(campo);

        if (valor == null || valor.isNull()) {
            return null;
        }
        
        String texto = valor.asString().trim();
        return texto.isEmpty() ? null : texto;
    }

    /** Asigna un número decimal que puede ser null. */
    static void ponerDouble(PreparedStatement ps, int posicion,
            JsonNode nodo, String campo) throws SQLException {

        JsonNode valor = nodo.get(campo);

        if (valor == null || valor.isNull()) {
            ps.setNull(posicion, Types.DOUBLE);
        } else {
            ps.setDouble(posicion, valor.doubleValue());
        }
    }

    // ---------------------------------------------------------------
    // XML
    // ---------------------------------------------------------------

    /** Texto de un hijo directo. Devuelve null si falta o está vacío. */
    static String texto(Element padre, String etiqueta) {

        Element hijo = hijo(padre, etiqueta);

        if (hijo == null) {
            return null;
        }

        String texto = hijo.getTextContent().trim();
        return texto.isEmpty() ? null : texto;
    }

    /** Primer hijo directo con esa etiqueta, o null. */
    static Element hijo(Element padre, String etiqueta) {

        List<Element> lista = hijos(padre, etiqueta);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Todos los hijos directos con esa etiqueta (lista vacía si padre es null). */
    static List<Element> hijos(Element padre, String etiqueta) {

        List<Element> lista = new ArrayList<>();

        if (padre == null) {
            return lista;
        }

        for (Node nodo = padre.getFirstChild(); nodo != null;
                nodo = nodo.getNextSibling()) {

            if (nodo instanceof Element elemento
                    && elemento.getTagName().equals(etiqueta)) {
                lista.add(elemento);
            }
        }
        return lista;
    }

    // ---------------------------------------------------------------
    // Contactos y horarios
    // ---------------------------------------------------------------

    static void insertarContacte(Connection con, String columna,
            String codiPropietari, String tipus, String valor)
            throws SQLException {

        if (tipus == null || valor == null) {
            return; // tipus y valor son NOT NULL
        }

        String sql = "INSERT INTO contactes (" + columna + ", tipus, valor) "
                + "VALUES (?, ?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codiPropietari);
            ps.setString(2, tipus);
            ps.setString(3, valor);
            ps.executeUpdate();
        }
    }

    static void insertarHorari(Connection con, String columna,
            String codiPropietari, String tipus, String descripcio,
            String zonaHoraria, String vigentDesDe, String vigentFinsA)
            throws SQLException {

        if (descripcio == null) {
            return; // descripcio es NOT NULL
        }

        String sql = "INSERT INTO horaris (" + columna + ", tipus, descripcio, "
                + "zona_horaria, vigent_des_de, vigent_fins_a) "
                + "VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codiPropietari);
            ps.setString(2, tipus);
            ps.setString(3, descripcio);
            ps.setString(4, zonaHoraria == null ? ZONA_POR_DEFECTO : zonaHoraria);
            ponerFecha(ps, 5, vigentDesDe);
            ponerFecha(ps, 6, vigentFinsA);
            ps.executeUpdate();
        }

        // Nota: las "franges" no se importan porque en todos los ficheros
        // vienen vacías. Cuando tengan datos, habrá que insertarlas en
        // franges_horari usando el codi que devuelve este INSERT.
    }

    private static void ponerFecha(PreparedStatement ps, int posicion,
            String fecha) throws SQLException {

        if (fecha == null) {
            ps.setNull(posicion, Types.DATE);
        } else {
            ps.setDate(posicion, Date.valueOf(LocalDate.parse(fecha)));
        }
    }
}
