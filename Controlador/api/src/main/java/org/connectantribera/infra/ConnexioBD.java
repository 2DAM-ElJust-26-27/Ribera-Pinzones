package org.connectantribera.infra;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Configuració immutable. Cada operació obri i tanca la seua connexió JDBC. */
public record ConnexioBD(String url, String usuari, String contrasenya) {
    public static ConnexioBD desDeEntorn() throws IOException {
        return desDeEntorn(carregarConfiguracioEntorn());
    }

    public static ConnexioBD desDeEntorn(Map<String, String> variables) {
        String url = optionalEnv(variables, "AD_DB_URL");
        if (url == null) {
            url = urlLocal(variables);
        }

        return new ConnexioBD(
                url,
                firstRequiredEnv(variables, "AD_DB_USER", "POSTGRES_USER"),
                firstRequiredEnv(variables, "AD_DB_PASSWORD", "POSTGRES_PASSWORD"));
    }

    public static ConnexioBD desDeEntornLocal() throws IOException {
        return desDeEntornLocal(carregarConfiguracioEntorn());
    }

    public static ConnexioBD desDeEntornLocal(Map<String, String> variables) {
        String url = urlLocal(variables);
        String usuari = requireEnv(variables, "POSTGRES_USER", "POSTGRES_USER");
        String contrasenya = requireEnv(variables, "POSTGRES_PASSWORD", "POSTGRES_PASSWORD");
        return new ConnexioBD(url, usuari, contrasenya);
    }

    public static Map<String, String> carregarConfiguracioEntorn() throws IOException {
        Map<String, String> variablesSistema = System.getenv();
        Map<String, String> variables = new HashMap<>(variablesSistema);
        Path fitxer = trobarFitxer();

        if (fitxer != null) {
            carregarFitxer(fitxer, variables, new HashSet<>(variablesSistema.keySet()));
        }

        return Map.copyOf(variables);
    }

    private static Path trobarFitxer() {
        Path directori = Path.of("").toAbsolutePath().normalize();
        Path fitxer = directori.resolve("Controlador").resolve("api").resolve(".env").normalize();
        return Files.isRegularFile(fitxer) ? fitxer : null;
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

    private static String firstRequiredEnv(
            Map<String, String> variables, String preferida, String alternativa) {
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

    private static void carregarFitxer(
            Path fitxer,
            Map<String, String> variables,
            Set<String> variablesSistema) throws IOException {
        List<String> linies = Files.readAllLines(fitxer);
        
        for (int i = 0; i < linies.size(); i++) {
            String linia = linies.get(i).trim();
            if (linia.isEmpty() || linia.startsWith("#")) {
                continue;
            }
            if (linia.startsWith("export ")) {
                linia = linia.substring("export ".length()).trim();
            }

            int separador = linia.indexOf('=');
            if (separador <= 0) {
                throw errorFormat(fitxer, i + 1);
            }

            String clau = linia.substring(0, separador).trim();
            if (!clau.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                throw errorFormat(fitxer, i + 1);
            }

            String valor = linia.substring(separador + 1).trim();
            if (valor.startsWith("\"") || valor.startsWith("'")) {
                char cometa = valor.charAt(0);
                if (valor.length() < 2 || valor.charAt(valor.length() - 1) != cometa) {
                    throw errorFormat(fitxer, i + 1);
                }
                valor = valor.substring(1, valor.length() - 1);
            }

            if (!variablesSistema.contains(clau)) {
                variables.put(clau, valor);
            }
        }
    }

    private static IllegalArgumentException errorFormat(Path fitxer, int linia) {
        return new IllegalArgumentException(
                "Format incorrecte al fitxer " + fitxer + ", línia " + linia);
    }

    public Connection obrir() throws SQLException {
        return DriverManager.getConnection(url, usuari, contrasenya);
    }

    // Evitem que el toString generat pel record incloga la contrasenya.
    @Override public String toString() { return "ConnexioBD[configuració JDBC]"; }
}
