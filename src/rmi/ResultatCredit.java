package rmi;

import model.EcheanceAmortissement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Objet DTO retourné lors d'une simulation ou demande de crédit bancaire.
 * Inclut le tableau d'amortissement complet.
 */
public class ResultatCredit implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean accorde;
    private String motif;
    private double montantDemande;
    private int dureeMois;
    private double mensualite;
    private double tauxAnnuel;
    private double montantTotalRembourser;
    private double ratioEndettement; // Pourcentage du salaire mensuel
    private List<EcheanceAmortissement> amortissements = new ArrayList<>();

    public ResultatCredit() {}

    // Constructeur en cas de refus
    public static ResultatCredit refuser(String motif) {
        ResultatCredit r = new ResultatCredit();
        r.accorde = false;
        r.motif = motif;
        return r;
    }

    // Constructeur en cas d'accord
    public static ResultatCredit accorder(double montantDemande, int dureeMois, double mensualite, 
                                          double tauxAnnuel, double montantTotalRembourser, 
                                          double ratioEndettement, String motif, 
                                          List<EcheanceAmortissement> amortissements) {
        ResultatCredit r = new ResultatCredit();
        r.accorde = true;
        r.montantDemande = montantDemande;
        r.dureeMois = dureeMois;
        r.mensualite = mensualite;
        r.tauxAnnuel = tauxAnnuel;
        r.montantTotalRembourser = montantTotalRembourser;
        r.ratioEndettement = ratioEndettement;
        r.motif = motif;
        r.amortissements = amortissements != null ? amortissements : new ArrayList<>();
        return r;
    }

    // Getters et Setters
    public boolean isAccorde() {
        return accorde;
    }

    public void setAccorde(boolean accorde) {
        this.accorde = accorde;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public double getMontantDemande() {
        return montantDemande;
    }

    public void setMontantDemande(double montantDemande) {
        this.montantDemande = montantDemande;
    }

    public int getDureeMois() {
        return dureeMois;
    }

    public void setDureeMois(int dureeMois) {
        this.dureeMois = dureeMois;
    }

    public double getMensualite() {
        return mensualite;
    }

    public void setMensualite(double mensualite) {
        this.mensualite = mensualite;
    }

    public double getTauxAnnuel() {
        return tauxAnnuel;
    }

    public void setTauxAnnuel(double tauxAnnuel) {
        this.tauxAnnuel = tauxAnnuel;
    }

    public double getMontantTotalRembourser() {
        return montantTotalRembourser;
    }

    public void setMontantTotalRembourser(double montantTotalRembourser) {
        this.montantTotalRembourser = montantTotalRembourser;
    }

    public double getRatioEndettement() {
        return ratioEndettement;
    }

    public void setRatioEndettement(double ratioEndettement) {
        this.ratioEndettement = ratioEndettement;
    }

    public List<EcheanceAmortissement> getAmortissements() {
        return amortissements;
    }

    public void setAmortissements(List<EcheanceAmortissement> amortissements) {
        this.amortissements = amortissements;
    }
}
