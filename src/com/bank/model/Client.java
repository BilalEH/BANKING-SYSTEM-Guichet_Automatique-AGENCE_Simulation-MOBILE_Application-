package com.bank.model;

import java.util.ArrayList;
import java.util.List;

public class Client extends Utilisateur {
    private String email;
    private String telephone;
    
    private List<Compte> comptes = new ArrayList<>();

    public Client() {
        super();
        this.role = RoleEnum.CLIENT; 
    }

    public Client(int id, String nom, String prenom, String motDePasse, String email, String telephone) {
        super(id, nom, prenom, motDePasse, RoleEnum.CLIENT);
        this.email = email;
        this.telephone = telephone;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<Compte> getComptes() { return comptes; }
    public void setComptes(List<Compte> comptes) { this.comptes = comptes; }
    
    @Override
    public String toString() {
        return "Client [" + id + "] " + nom + " " + prenom + " (Comptes: " + comptes.size() + ")";
    }
}