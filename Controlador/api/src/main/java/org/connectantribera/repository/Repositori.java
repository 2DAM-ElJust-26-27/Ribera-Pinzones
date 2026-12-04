package org.connectantribera.repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.connectantribera.model.Centres;
import org.connectantribera.model.Collectius;
import org.connectantribera.model.Comarques;
import org.connectantribera.model.Contactes;
import org.connectantribera.model.Entitats;
import org.connectantribera.model.FormesJuridiques;
import org.connectantribera.model.FrangesHorari;
import org.connectantribera.model.Horaris;
import org.connectantribera.model.Recursos;
import org.connectantribera.model.Serveis;
import org.connectantribera.model.Territori;
import org.connectantribera.model.TipusCentre;

public final class Repositori {

    public Recursos llistarRecursos(Connection connexio) throws SQLException {
        return new Recursos(
            carregarFormesJuridiques(connexio),
            carregarTipusCentres(connexio),
            carregarCollectius(connexio),
            carregarComarques(connexio),
            carregarTerritori(connexio),
            carregarEntitats(connexio),
            carregarCentres(connexio),
            carregarServeis(connexio),
            carregarContactes(connexio),
            carregarHoraris(connexio),
            carregarFrangesHorari(connexio)
        );
    }

    private List<FormesJuridiques> carregarFormesJuridiques(Connection connexio) throws SQLException {
        List<FormesJuridiques> formes = new ArrayList<>();
        String sql = "SELECT codi, nom FROM ribera.formes_juridiques ORDER BY codi";

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) formes.add(maparFormaJuridica(resultat));
        }

        return formes;
    }

    private FormesJuridiques maparFormaJuridica(ResultSet fila) throws SQLException {
        FormesJuridiques forma = new FormesJuridiques();
        forma.setCodi(fila.getString("codi"));
        forma.setNom(fila.getString("nom"));
        return forma;
    }

    private List<TipusCentre> carregarTipusCentres(Connection connexio) throws SQLException {
        List<TipusCentre> tipusCentres = new ArrayList<>();
        String sql = "SELECT codi, nom FROM ribera.tipus_centre ORDER BY codi";

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) tipusCentres.add(maparTipusCentre(resultat));
        }

        return tipusCentres;
    }

    private TipusCentre maparTipusCentre(ResultSet fila) throws SQLException {
        TipusCentre tipusCentre = new TipusCentre();
        tipusCentre.setCodi(fila.getString("codi"));
        tipusCentre.setNom(fila.getString("nom"));
        return tipusCentre;
    }

    private List<Collectius> carregarCollectius(Connection connexio) throws SQLException {
        List<Collectius> collectius = new ArrayList<>();
        String sql = "SELECT codi, nom FROM ribera.collectius ORDER BY codi";

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) collectius.add(maparCollectiu(resultat));
        }

        return collectius;
    }

    private Collectius maparCollectiu(ResultSet fila) throws SQLException {
        Collectius collectiu = new Collectius();
        collectiu.setCodi(fila.getString("codi"));
        collectiu.setNom(fila.getString("nom"));
        return collectiu;
    }

    private List<Comarques> carregarComarques(Connection connexio) throws SQLException {
        List<Comarques> comarques = new ArrayList<>();
        String sql = "SELECT codi, nom FROM ribera.comarques ORDER BY codi";

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) comarques.add(maparComarca(resultat));
        }

        return comarques;
    }

    private Comarques maparComarca(ResultSet fila) throws SQLException {
        Comarques comarca = new Comarques();
        comarca.setCodi(fila.getString("codi"));
        comarca.setNom(fila.getString("nom"));
        return comarca;
    }

    private List<Territori> carregarTerritori(Connection connexio) throws SQLException {
        List<Territori> municipis = new ArrayList<>();
        String sql = "SELECT codi, nom, comarca_codi FROM ribera.territori ORDER BY codi";

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) municipis.add(maparMunicipi(resultat));
        }

        return municipis;
    }

    private Territori maparMunicipi(ResultSet fila) throws SQLException {
        Territori municipi = new Territori();
        municipi.setCodi(fila.getString("codi"));
        municipi.setNom(fila.getString("nom"));
        municipi.setComarcaCodi(fila.getString("comarca_codi"));
        return municipi;
    }

    private List<Entitats> carregarEntitats(Connection connexio) throws SQLException {
        List<Entitats> entitats = new ArrayList<>();
        String sql = """
            SELECT codi, nom, forma_juridica_codi, sector, adreca, territori_codi, codi_postal
            FROM ribera.entitats
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) entitats.add(maparEntitat(resultat));
        }

        return entitats;
    }

    private Entitats maparEntitat(ResultSet fila) throws SQLException {
        Entitats entitat = new Entitats();
        entitat.setCodi(fila.getString("codi"));
        entitat.setNom(fila.getString("nom"));
        entitat.setFormaJuridicaCodi(fila.getString("forma_juridica_codi"));
        entitat.setSector(fila.getString("sector"));
        entitat.setAdreca(fila.getString("adreca"));
        entitat.setTerritoriCodi(fila.getString("territori_codi"));
        entitat.setCodiPostal(fila.getString("codi_postal"));
        return entitat;
    }

    private List<Centres> carregarCentres(Connection connexio) throws SQLException {
        List<Centres> centres = new ArrayList<>();
        String sql = """
            SELECT codi, nom, tipus_centre_codi, titular_codi, gestor_codi, adreca,
                territori_codi, codi_postal, latitud, longitud, precisio_punt, imatge
            FROM ribera.centres
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) centres.add(maparCentre(resultat));
        }

        return centres;
    }

    private Centres maparCentre(ResultSet fila) throws SQLException {
        Centres centre = new Centres();
        centre.setCodi(fila.getString("codi"));
        centre.setNom(fila.getString("nom"));
        centre.setTipusCentreCodi(fila.getString("tipus_centre_codi"));
        centre.setTitularCodi(fila.getString("titular_codi"));
        centre.setGestorCodi(fila.getString("gestor_codi"));
        centre.setAdreca(fila.getString("adreca"));
        centre.setTerritoriCodi(fila.getString("territori_codi"));
        centre.setCodiPostal(fila.getString("codi_postal"));
        centre.setLatitud(fila.getObject("latitud", Double.class));
        centre.setLongitud(fila.getObject("longitud", Double.class));
        centre.setPrecisioPunt(fila.getString("precisio_punt"));
        centre.setImatge(fila.getString("imatge"));
        return centre;
    }

    private List<Serveis> carregarServeis(Connection connexio) throws SQLException {
        List<Serveis> serveis = new ArrayList<>();
        String sql = """
            SELECT codi, nom, descripcio, modalitat_codi, via_acces, cobertura, imatge, observacions
            FROM ribera.serveis
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) serveis.add(maparServei(resultat));
        }

        return serveis;
    }

    private Serveis maparServei(ResultSet fila) throws SQLException {
        Serveis servei = new Serveis();
        servei.setCodi(fila.getString("codi"));
        servei.setNom(fila.getString("nom"));
        servei.setDescripcio(fila.getString("descripcio"));
        servei.setModalitatCodi(fila.getString("modalitat_codi"));
        servei.setViaAcces(fila.getString("via_acces"));
        servei.setCobertura(fila.getString("cobertura"));
        servei.setImatge(fila.getString("imatge"));
        servei.setObservacions(fila.getString("observacions"));
        return servei;
    }

    private List<Contactes> carregarContactes(Connection connexio) throws SQLException {
        List<Contactes> contactes = new ArrayList<>();
        String sql = """
            SELECT codi, entitat_codi, centre_codi, servei_codi, tipus, valor
            FROM ribera.contactes
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) contactes.add(maparContacte(resultat));
        }

        return contactes;
    }

    private Contactes maparContacte(ResultSet fila) throws SQLException {
        Contactes contacte = new Contactes();
        contacte.setCodi(fila.getLong("codi"));
        contacte.setEntitatCodi(fila.getString("entitat_codi"));
        contacte.setCentreCodi(fila.getString("centre_codi"));
        contacte.setServeiCodi(fila.getString("servei_codi"));
        contacte.setTipus(fila.getString("tipus"));
        contacte.setValor(fila.getString("valor"));
        return contacte;
    }

    private List<Horaris> carregarHoraris(Connection connexio) throws SQLException {
        List<Horaris> horaris = new ArrayList<>();
        String sql = """
            SELECT codi, entitat_codi, centre_codi, servei_codi, tipus, descripcio,
                zona_horaria, vigent_des_de, vigent_fins_a
            FROM ribera.horaris
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) horaris.add(maparHorari(resultat));
        }

        return horaris;
    }

    private Horaris maparHorari(ResultSet fila) throws SQLException {
        Horaris horari = new Horaris();
        horari.setCodi(fila.getLong("codi"));
        horari.setEntitatCodi(fila.getString("entitat_codi"));
        horari.setCentreCodi(fila.getString("centre_codi"));
        horari.setServeiCodi(fila.getString("servei_codi"));
        horari.setTipus(fila.getString("tipus"));
        horari.setDescripcio(fila.getString("descripcio"));
        horari.setZonaHoraria(fila.getString("zona_horaria"));
        horari.setVigentDesDe(fila.getString("vigent_des_de"));
        horari.setVigentFinsA(fila.getString("vigent_fins_a"));
        return horari;
    }

    private List<FrangesHorari> carregarFrangesHorari(Connection connexio) throws SQLException {
        List<FrangesHorari> franges = new ArrayList<>();
        String sql = """
            SELECT codi, horari_codi, dia_setmana, hora_inici, hora_fi, final_dia_seguent
            FROM ribera.franges_horari
            ORDER BY codi
            """;

        try (PreparedStatement sentencia = connexio.prepareStatement(sql);
             ResultSet resultat = sentencia.executeQuery()) {
            while (resultat.next()) franges.add(maparFranjaHorari(resultat));
        }

        return franges;
    }

    private FrangesHorari maparFranjaHorari(ResultSet fila) throws SQLException {
        FrangesHorari franja = new FrangesHorari();
        franja.setCodi(fila.getLong("codi"));
        franja.setHorariCodi(fila.getLong("horari_codi"));
        franja.setDiaSetmana(fila.getString("dia_setmana"));
        franja.setHoraInici(fila.getString("hora_inici"));
        franja.setHoraFi(fila.getString("hora_fi"));
        franja.setFinalDiaSeguent(fila.getBoolean("final_dia_seguent"));
        return franja;
    }
}
