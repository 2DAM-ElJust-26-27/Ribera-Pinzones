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

    public void getRecursos(Context ctx) throws SQLException {
        try {
            ctx.json(servei.getClass().getMethod("llistarRecursos").invoke(servei));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No s'han pogut llistar els recursos", e);
        }
    }
}
