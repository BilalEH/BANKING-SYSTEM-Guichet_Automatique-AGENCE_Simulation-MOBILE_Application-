package com.bank.simulation;
import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class TacheClient {
    private int idClient;
    private TypeOperation typeOperation;
    private double montant;
    private Compte compteSource;
    private Compte compteDestination;

    public TacheClient(int id, TypeOperation type, double montant) {
        this.idClient = id;
        this.typeOperation = type;
        this.montant = montant;
    }
    // Getters Setters
    public int getIdClient() { return idClient; }
    public TypeOperation getTypeOperation() { return typeOperation; }
    public double getMontant() { return montant; }
    public Compte getCompteSource() { return compteSource; }
    public void setCompteSource(Compte c) { this.compteSource = c; }
    public Compte getCompteDestination() { return compteDestination; }
    public void setCompteDestination(Compte c) { this.compteDestination = c; }
}