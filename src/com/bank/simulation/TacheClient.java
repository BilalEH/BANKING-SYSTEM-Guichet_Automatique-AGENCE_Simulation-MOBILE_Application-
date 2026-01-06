package com.bank.simulation;

import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class TacheClient {
    private int idClient;
    private TypeOperation typeOperation;
    private double montant;
    private long tempsArrivee;
    
    // NOUVEAU: Le compte sur lequel l'opération va se faire
    private Compte compteCible;

    public TacheClient(int id, TypeOperation type, double montant) {
        this.idClient = id;
        this.typeOperation = type;
        this.montant = montant;
        this.tempsArrivee = System.currentTimeMillis();
    }

    // Getters & Setters
    public int getIdClient() { return idClient; }
    public TypeOperation getTypeOperation() { return typeOperation; }
    public double getMontant() { return montant; }
    
    public Compte getCompteCible() { return compteCible; }
    public void setCompteCible(Compte compteCible) { this.compteCible = compteCible; }

    @Override
    public String toString() {
        return "Client #" + idClient + " (" + typeOperation + " " + montant + "DH)";
    }
}