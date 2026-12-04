package org.connectantribera.service;

import java.sql.SQLException;
import java.sql.Connection;

import org.connectantribera.infra.ConnexioBD;
import org.connectantribera.model.Recursos;
import org.connectantribera.repository.Repositori;

public final class Servici {
    private final ConnexioBD configuracio;
    private final Repositori repositori;

    public Servici(ConnexioBD configuracio, Repositori repositori) {
        this.configuracio = configuracio;
        this.repositori = repositori;
    }

    public Recursos llistarRecursos() throws SQLException {
        try (Connection connexio = configuracio.obrir()) {
            return repositori.llistarRecursos(connexio);
        }
    }
}
