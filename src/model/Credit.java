package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant un dossier de crédit bancaire.
 */
public class Credit implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idCredit;
    private int idClient;
    private double montantDemande;
    private int dureeMois;
    private double mensualite;
    private double tauxInteret;
    private String statut; // "ACCORDE" ou "REFUSE"
    private String motif;
    private Timestamp dateDemande;

    public Credit() {}

    public Credit(int idCredit, int idClient, double montantDemande, int dureeMois, double mensualite, double tauxInteret, String statut, String motif, Timestamp dateDemande) {
        this.idCredit = idCredit;
        this.idClient = idClient;
        this.montantDemande = montantDemande;
        this.dureeMois = dureeMois;
        this.mensualite = mensualite;
        this.tauxInteret = tauxInteret;
        this.statut = statut;
        this.motif = motif;
        this.dateDemande = dateDemande;
    }

    public int getIdCredit() {
        return idCredit;
    }

    public void setIdCredit(int idCredit) {
        this.idCredit = idCredit;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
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

    public double getTauxInteret() {
        return tauxInteret;
    }

    public void setTauxInteret(double tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Timestamp getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(Timestamp dateDemande) {
        this.dateDemande = dateDemande;
    }
}
