package com.bank.model;

public class CompteEpargne extends Compte {
    private double tauxInteret;

    public CompteEpargne(String rib, double solde, Client client, double taux) {
        super(rib, solde, client, TypeCompte.EPARGNE);
        this.tauxInteret = taux;
    }

    @Override
    public void retirer(double montant) throws Exception {
        if (solde >= montant) {
            solde -= montant;
        } else {
            throw new Exception("Solde insuffisant ! (Epargne sans découvert)");
        }
    }
    
    public void appliquerInterets() {
        this.solde += (this.solde * tauxInteret / 100);
    }
}