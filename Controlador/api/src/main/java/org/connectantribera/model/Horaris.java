package org.connectantribera.model;

public class Horaris {
    private long codi;
    private String entitatCodi;
    private String centreCodi;
    private String serveiCodi;
    private String tipus;
    private String descripcio;
    private String zonaHoraria;
    private String vigentDesDe;
    private String vigentFinsA;

    public long getCodi() { return codi; }
    public void setCodi(long codi) { this.codi = codi; }
    public String getEntitatCodi() { return entitatCodi; }
    public void setEntitatCodi(String entitatCodi) { this.entitatCodi = entitatCodi; }
    public String getCentreCodi() { return centreCodi; }
    public void setCentreCodi(String centreCodi) { this.centreCodi = centreCodi; }
    public String getServeiCodi() { return serveiCodi; }
    public void setServeiCodi(String serveiCodi) { this.serveiCodi = serveiCodi; }
    public String getTipus() { return tipus; }
    public void setTipus(String tipus) { this.tipus = tipus; }
    public String getDescripcio() { return descripcio; }
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }
    public String getZonaHoraria() { return zonaHoraria; }
    public void setZonaHoraria(String zonaHoraria) { this.zonaHoraria = zonaHoraria; }
    public String getVigentDesDe() { return vigentDesDe; }
    public void setVigentDesDe(String vigentDesDe) { this.vigentDesDe = vigentDesDe; }
    public String getVigentFinsA() { return vigentFinsA; }
    public void setVigentFinsA(String vigentFinsA) { this.vigentFinsA = vigentFinsA; }
}
