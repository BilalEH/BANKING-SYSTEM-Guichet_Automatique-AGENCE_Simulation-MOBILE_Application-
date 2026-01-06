package com.bank.model;

public class CompteCourant extends Compte {
    private double decouvertAutorise;

    public CompteCourant(String rib, double solde, Client client, double decouvert) {
        super(rib, solde, client, TypeCompte.COURANT);
        this.decouvertAutorise = decouvert;
    }

    @Override
    public void retirer(double montant) throws Exception {
        if (solde + decouvertAutorise >= montant) {
            solde -= montant;
        } else {
            throw new Exception("Solde insuffisant (Découvert dépassé) !");
        }
    }

    public double getDecouvertAutorise() { return decouvertAutorise; }
    public void setDecouvertAutorise(double decouvertAutorise) { this.decouvertAutorise = decouvertAutorise; }
}