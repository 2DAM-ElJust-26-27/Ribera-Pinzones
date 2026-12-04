package org.connectantribera.infra;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConfiguracioEntorn {
    private static final String VARIABLE_FITXER = "APP_ENV_FILE";

    private ConfiguracioEntorn() {
    }

    public static Map<String, String> carregar() throws IOException {
        Map<String, String> variablesSistema = System.getenv();
        Map<String, String> variables = new HashMap<>(variablesSistema);
        Path fitxer = trobarFitxer(variablesSistema);

        if (fitxer != null) {
            carregarFitxer(fitxer, variables, new HashSet<>(variablesSistema.keySet()));
        }

        return Map.copyOf(variables);
    }

    private static Path trobarFitxer(Map<String, String> variablesSistema) {
        Path directori = Path.of("").toAbsolutePath().normalize();
        String rutaConfigurada = variablesSistema.get(VARIABLE_FITXER);
        if (rutaConfigurada != null && !rutaConfigurada.isBlank()) {
            Path fitxer = Path.of(rutaConfigurada);
            if (!fitxer.isAbsolute()) {
                fitxer = directori.resolve(fitxer);
            }
            fitxer = fitxer.normalize();
            if (!Files.isRegularFile(fitxer)) {
                throw new IllegalArgumentException(
                        "No s'ha trobat el fitxer indicat per " + VARIABLE_FITXER + ": " + fitxer);
            }
            return fitxer;
        }

        List<Path> candidats = new ArrayList<>();
        candidats.add(directori.resolve(".env"));
        candidats.add(directori.resolve("Controlador").resolve(".env"));
        candidats.add(directori.resolve("Controlador").resolve("api").resolve(".env"));

        return candidats.stream()
                .map(Path::normalize)
                .filter(Files::isRegularFile)
                .findFirst()
                .orElse(null);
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
}
