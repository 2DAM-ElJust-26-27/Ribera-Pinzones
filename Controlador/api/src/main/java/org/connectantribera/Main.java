package org.connectantribera;

import io.javalin.Javalin;

import java.sql.SQLException;
import java.util.Map;
import org.connectantribera.controller.Controlador;
import org.connectantribera.infra.ConnexioBD;
import org.connectantribera.infra.ConfiguracioEntorn;
import org.connectantribera.service.Servici;
import org.connectantribera.view.JsonView;
import org.connectantribera.repository.Repositori;

/** Punt de composició inicial. Les rutes del directori s'afegiran posteriorment. */
public final class Main {
    public static void main(String[] args) throws java.io.IOException {
        Map<String, String> variables = ConfiguracioEntorn.carregar();
        ConnexioBD configuracio = ConnexioBD.desDeEntorn(variables);
        Repositori repositori = new Repositori();
        Servici servei = new Servici(configuracio, repositori);
        JsonView vista = new JsonView();
        Controlador controlador = new Controlador(servei);
        int port = Integer.parseInt(variables.getOrDefault("API_PORT", "8080"));

        Javalin app = Javalin.create(config -> {
            
            config.bundledPlugins.enableCors(
                cors -> cors.addRule(rule -> rule.anyHost())
            );
            
            config.routes.get("/api/recursos", ctx -> controlador.getRecursos(ctx));
            
            config.routes.exception(IllegalArgumentException.class, 
                (error, ctx) -> vista.error(ctx, 400, error.getMessage())
            );
            
            config.routes.exception(SQLException.class, 
                (error, ctx) -> vista.error(ctx, 500, "No s'ha pogut consultar el cataleg")
            );
        });
        app.start("0.0.0.0", port);
    }
}
