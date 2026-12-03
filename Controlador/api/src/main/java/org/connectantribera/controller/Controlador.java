package org.connectantribera.controller;

import io.javalin.http.Context;
import java.sql.SQLException;
import org.connectantribera.service.Servici;
import org.connectantribera.view.JsonView;

public final class Controlador {
    private final Servici servei;
    private final JsonView vista;

    public Controlador(Servici servei, JsonView vista) { 
        this.servei = servei; 
        this.vista = vista; 
    }

    public void get(Context ctx) throws SQLException {
        String tipus = ctx.pathParam("cataleg");

        if (tipus == null || tipus.trim().isEmpty()) {
            throw new IllegalArgumentException("Falta el paràmetre 'cataleg'");
        }
        
        ctx.json(servei.llistarTipus(tipus));
    }
}
