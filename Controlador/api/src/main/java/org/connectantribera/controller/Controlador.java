package org.connectantribera.controller;

import io.javalin.http.Context;
import java.sql.SQLException;
import org.connectantribera.service.Servici;

public final class Controlador {
    private final Servici servei;

    public Controlador(Servici servei) {
        this.servei = servei;
    }

    public void getRecursos(Context ctx) throws SQLException {
        ctx.json(servei.llistarRecursos());
    }
}
