package org.connectantribera.view;

import io.javalin.http.Context;
import java.util.Map;

public class JsonView {
    public void error(Context ctx, int codi, String missatge) {
        ctx.status(codi).json(Map.of("estat", "error", "missatge", missatge));
    }
}
