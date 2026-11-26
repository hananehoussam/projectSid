package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant un client de la banque.
 * Implémente Serializable pour permettre le transfert via RMI.
 */
public class Client implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idClient;
    private String nom;
    private String prenom;
    private int age;
    private double salaire;
    private String email;
    private String motDePasse;
    private Timestamp dateCreation;

    // Constructeur vide nécessaire pour la sérialisation / instanciation souple
    public Client() {}

    // Constructeur complet avec ID
    public Client(int idClient, String nom, String prenom, int age, double salaire, String email, String motDePasse, Timestamp dateCreation) {
        this.idClient = idClient;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.salaire = salaire;
        this.email = email;
        this.motDePasse = motDePasse;
        this.dateCreation = dateCreation;
    }

    // Constructeur pour l'inscription d'un nouveau client (sans ID ni date)
    public Client(String nom, String prenom, int age, double salaire, String email, String motDePasse) {
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.salaire = salaire;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    // Getters et Setters
    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getSalaire() {
        return salaire;
    }

    public void setSalaire(double salaire) {
        this.salaire = salaire;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Timestamp getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Timestamp dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return "Client [ID=" + idClient + ", Nom=" + getNomComplet() + ", Email=" + email + ", Salaire=" + salaire + "]";
    }
}
