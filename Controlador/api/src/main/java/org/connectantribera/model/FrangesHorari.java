package org.connectantribera.model;

public class FrangesHorari {
    private long codi;
    private long horariCodi;
    private String diaSetmana;
    private String horaInici;
    private String horaFi;
    private boolean finalDiaSeguent;

    public long getCodi() { return codi; }
    public void setCodi(long codi) { this.codi = codi; }
    public long getHorariCodi() { return horariCodi; }
    public void setHorariCodi(long horariCodi) { this.horariCodi = horariCodi; }
    public String getDiaSetmana() { return diaSetmana; }
    public void setDiaSetmana(String diaSetmana) { this.diaSetmana = diaSetmana; }
    public String getHoraInici() { return horaInici; }
    public void setHoraInici(String horaInici) { this.horaInici = horaInici; }
    public String getHoraFi() { return horaFi; }
    public void setHoraFi(String horaFi) { this.horaFi = horaFi; }
    public boolean isFinalDiaSeguent() { return finalDiaSeguent; }
    public void setFinalDiaSeguent(boolean finalDiaSeguent) { this.finalDiaSeguent = finalDiaSeguent; }
}
