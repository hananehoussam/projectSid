package model;

import java.io.Serializable;

/**
 * Ligne du tableau d'amortissement d'un crédit bancaire.
 * Représente une mensualité avec la décomposition en capital et intérêts.
 */
public class EcheanceAmortissement implements Serializable {
    private static final long serialVersionUID = 1L;

    private int numeroMois;
    private double mensualite;
    private double partCapital;
    private double partInteret;
    private double capitalRestantDu;

    public EcheanceAmortissement() {}

    public EcheanceAmortissement(int numeroMois, double mensualite, double partCapital, double partInteret, double capitalRestantDu) {
        this.numeroMois = numeroMois;
        this.mensualite = mensualite;
        this.partCapital = partCapital;
        this.partInteret = partInteret;
        this.capitalRestantDu = capitalRestantDu;
    }

    public int getNumeroMois() {
        return numeroMois;
    }

    public void setNumeroMois(int numeroMois) {
        this.numeroMois = numeroMois;
    }

    public double getMensualite() {
        return mensualite;
    }

    public void setMensualite(double mensualite) {
        this.mensualite = mensualite;
    }

    public double getPartCapital() {
        return partCapital;
    }

    public void setPartCapital(double partCapital) {
        this.partCapital = partCapital;
    }

    public double getPartInteret() {
        return partInteret;
    }

    public void setPartInteret(double partInteret) {
        this.partInteret = partInteret;
    }

    public double getCapitalRestantDu() {
        return capitalRestantDu;
    }

    public void setCapitalRestantDu(double capitalRestantDu) {
        this.capitalRestantDu = capitalRestantDu;
    }
}
