package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant un taux de change entre deux devises.
 */
public class TauxChange implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idTaux;
    private String deviseSource; // Ex: EUR, USD, DZD
    private String deviseCible;  // Ex: DZD, EUR, USD
    private double taux;
    private Timestamp dateMiseAJour;

    public TauxChange() {}

    public TauxChange(int idTaux, String deviseSource, String deviseCible, double taux, Timestamp dateMiseAJour) {
        this.idTaux = idTaux;
        this.deviseSource = deviseSource;
        this.deviseCible = deviseCible;
        this.taux = taux;
        this.dateMiseAJour = dateMiseAJour;
    }

    public int getIdTaux() {
        return idTaux;
    }

    public void setIdTaux(int idTaux) {
        this.idTaux = idTaux;
    }

    public String getDeviseSource() {
        return deviseSource;
    }

    public void setDeviseSource(String deviseSource) {
        this.deviseSource = deviseSource;
    }

    public String getDeviseCible() {
        return deviseCible;
    }

    public void setDeviseCible(String deviseCible) {
        this.deviseCible = deviseCible;
    }

    public double getTaux() {
        return taux;
    }

    public void setTaux(double taux) {
        this.taux = taux;
    }

    public Timestamp getDateMiseAJour() {
        return dateMiseAJour;
    }

    public void setDateMiseAJour(Timestamp dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }

    @Override
    public String toString() {
        return deviseSource + " -> " + deviseCible + " : " + taux;
    }
}
