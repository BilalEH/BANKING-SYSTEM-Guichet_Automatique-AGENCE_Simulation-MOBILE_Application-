

package com.bank.simulation;
import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class TacheClient {
    private int idClient;
    private TypeOperation typeOperation;
    private double montant;
    private Compte compteCible;
    
    private Compte compteSource; // Compte Cible القديم
    private Compte compteDestination; // الجديد للتحويل

    public TacheClient(int id, TypeOperation type, double montant) {
        this.idClient = id;
        this.typeOperation = type;
        this.montant = montant;
    }

    // Getters & Setters
    public int getIdClient() { return idClient; }
    public TypeOperation getTypeOperation() { return typeOperation; }
    public double getMontant() { return montant; }
    
    public Compte getCompteSource() { return compteSource; }
    public void setCompteSource(Compte c) { this.compteSource = c; }
    
    public Compte getCompteDestination() { return compteDestination; }
    public void setCompteDestination(Compte c) { this.compteDestination = c; }
    
    public Compte getCompteCible() {
    	return compteCible;
    }
    
    public void setCompteCible(Compte compteCible) {
    	this.compteCible = compteCible;
    }

    @Override
    public String toString() {
        return "Client #" + idClient + " (" + typeOperation + " " + montant + "DH)";
    }
}

   