package org.connectantribera.infra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

/** Configuració immutable. Cada operació obri i tanca la seua connexió JDBC. */
public record ConnexioBD(String url, String usuari, String contrasenya) {
    
    
    public static ConnexioBD desDeEntorn() throws java.io.IOException {
        return desDeEntorn(ConfiguracioEntorn.carregar());
    }

    public static ConnexioBD desDeEntorn(Map<String, String> variables) {
        String url = optionalEnv(variables, "AD_DB_URL");
        if (url == null) {
            url = urlLocal(variables);
        }

        String usuari = firstRequiredEnv(variables, "AD_DB_USER", "POSTGRES_USER");
        String contrasenya = firstRequiredEnv(variables, "AD_DB_PASSWORD", "POSTGRES_PASSWORD");
        return new ConnexioBD(url, usuari, contrasenya);
    }

    public static ConnexioBD desDeEntornLocal() throws java.io.IOException {
        return desDeEntornLocal(ConfiguracioEntorn.carregar());
    }

    public static ConnexioBD desDeEntornLocal(Map<String, String> variables) {
        String url = urlLocal(variables);
        String usuari = requireEnv(variables, "POSTGRES_USER", "POSTGRES_USER");
        String contrasenya = requireEnv(variables, "POSTGRES_PASSWORD", "POSTGRES_PASSWORD");
        return new ConnexioBD(url, usuari, contrasenya);
    }

    private static String urlLocal(Map<String, String> variables) {
        String baseDades = requireEnv(variables, "POSTGRES_DB", "POSTGRES_DB");
        String port = optionalEnv(variables, "POSTGRES_PORT");
        if (port == null) {
            port = "5432";
        }
        return "jdbc:postgresql://localhost:" + port + "/" + baseDades
                + "?currentSchema=ribera,public";
    }

    private static String firstRequiredEnv(Map<String, String> variables, String preferida, String alternativa) {
        String valor = optionalEnv(variables, preferida);
        if (valor != null) {
            return valor;
        }
        return requireEnv(variables, alternativa, preferida + " o " + alternativa);
    }

    private static String requireEnv(Map<String, String> variables, String nom, String missatge) {
        String valor = optionalEnv(variables, nom);
        if (valor == null) {
            throw new IllegalArgumentException("Falta la variable d'entorn " + missatge);
        }
        return valor;
    }

    private static String optionalEnv(Map<String, String> variables, String nom) {
        String valor = variables.get(nom);
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor;
    }

    public Connection obrir() throws SQLException {
        return DriverManager.getConnection(url, usuari, contrasenya);
    }

    // Evitem que el toString generat pel record incloga la contrasenya.
    @Override public String toString() { return "ConnexioBD[configuració JDBC]"; }
}
