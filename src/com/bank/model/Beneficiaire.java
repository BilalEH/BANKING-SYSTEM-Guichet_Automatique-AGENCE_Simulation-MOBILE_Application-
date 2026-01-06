package com.bank.model;

public class Beneficiaire {
    private int id;
    private String nom;
    private String rib;
    private int clientId;

    public Beneficiaire(int id, String nom, String rib, int clientId) {
        this.id = id;
        this.nom = nom;
        this.rib = rib;
        this.clientId = clientId;
    }
    // Getters
    public String getNom() { return nom; }
    public String getRib() { return rib; }
    public int getClientId() { return clientId; }
}