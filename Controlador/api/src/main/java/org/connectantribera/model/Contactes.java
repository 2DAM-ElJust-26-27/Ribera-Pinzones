package org.connectantribera.model;

public class Contactes {
    private long codi;
    private String entitatCodi;
    private String centreCodi;
    private String serveiCodi;
    private String tipus;
    private String valor;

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
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
}
