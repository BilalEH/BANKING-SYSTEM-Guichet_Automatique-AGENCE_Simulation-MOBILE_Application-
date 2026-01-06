package com.bank.model;

import java.util.Date;

public abstract class Compte {
    protected int id;
    protected String rib;
    protected double solde;
    protected Date dateCreation;
    protected Client client;
    protected TypeCompte type;

    public Compte(String rib, double solde, Client client, TypeCompte type) {
        this.rib = rib;
        this.solde = solde;
        this.client = client;
        this.type = type;
        this.dateCreation = new Date();
    }

    // Getters
    public String getRib() { return rib; }
    public double getSolde() { return solde; }
    public TypeCompte getType() { return type; }
    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    // Méthodes Abstraites
    public abstract void retirer(double montant) throws Exception;
    
    public void verser(double montant) {
        this.solde += montant;
    }
    
    @Override
    public String toString() {
        return type + " [RIB: " + rib + "] Solde: " + solde + " DH";
    }
}