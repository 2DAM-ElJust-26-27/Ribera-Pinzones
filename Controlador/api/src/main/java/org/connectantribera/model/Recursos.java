package org.connectantribera.model;

import java.util.List;

public record Recursos(
        List<FormesJuridiques> formesJuridiques,
        List<TipusCentre> tipusCentres,
        List<Collectius> collectius,
        List<Comarques> comarques,
        List<Territori> territori,
        List<Entitats> entitats,
        List<Centres> centres,
        List<Serveis> serveis,
        List<Contactes> contactes,
        List<Horaris> horaris,
        List<FrangesHorari> frangesHorari) {
}
