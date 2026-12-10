package com.stockpro.model;

import com.stockpro.exception.ExceptionMetier;

public class Produit {

    private int id;
    private String nom;
    private int prixVente;
    private int seuilAlerte;
    private boolean actif;

    public Produit(String nom, int prixVente, int seuilAlerte) {
        validerNom(nom);
        validerPrix(prixVente);
        validerSeuil(seuilAlerte);

        //this.id = 0;
        this.nom = nom;
        this.prixVente = prixVente;
        this.seuilAlerte = seuilAlerte;
        this.actif = true;
    }

    private void validerNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new ExceptionMetier("Le nom du produit ne peut pas être vide.");
        }
    }

    private void validerPrix(int prixVente) {
        if (prixVente <= 0) {
            throw new ExceptionMetier("Le prix doit être supérieur à 0.");
        }
    }

    private void validerSeuil(int seuilAlerte) {
        if (seuilAlerte < 0) {
            throw new ExceptionMetier("Le seuil ne peut pas être négatif.");
        }
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        validerNom(nom);
        this.nom = nom;
    }

    public int getPrixVente() {
        return prixVente;
    }

    public void setPrixVente(int prixVente) {
        validerPrix(prixVente);
        this.prixVente = prixVente;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        validerSeuil(seuilAlerte);
        this.seuilAlerte = seuilAlerte;
    }

    public boolean isActif() {
        return actif;
    }

    public void desactiver() {
        this.actif = false;
    }

    public void activer() {
        this.actif = true;
    }

    private void validerId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant du produit doit être supérieur à zéro.");
        }
    }
    public void setId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("L'identifiant a déjà été attribué.");
        }
        validerId(id);
        this.id = id;
    }
}