package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.bank.model.Client;
import com.bank.model.Compte;
import com.bank.model.CompteCourant;
import com.bank.model.CompteEpargne;

public class CompteDAO {

    // Cette méthode récupère tous les comptes d'un client spécifique
    public List<Compte> getComptesByClient(Client client) {
        List<Compte> comptes = new ArrayList<>();
        Connection con = null;

        try {
            con = DbConnection.getConnection();
            String sql = "SELECT * FROM comptes WHERE client_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, client.getId()); // On utilise l'ID du client connecté
            
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Compte compte = null;
                String type = rs.getString("type_compte");
                String rib = rs.getString("rib");
                double solde = rs.getDouble("solde");
                int id = rs.getInt("id");

                // Ici on décide si c'est un Compte Courant ou Epargne
                if ("COURANT".equals(type)) {
                    double decouvert = rs.getDouble("decouvert_autorise");
                    compte = new CompteCourant(rib, solde, client, decouvert);
                } else if ("EPARGNE".equals(type)) {
                    double taux = rs.getDouble("taux_interet");
                    compte = new CompteEpargne(rib, solde, client, taux);
                }

                if (compte != null) {
                    compte.setId(id); // Très important pour les virements plus tard
                    comptes.add(compte);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return comptes;
    }
    
    // Méthode pour mettre à jour le solde (utilisée après un retrait/virement)
    public void updateSolde(Compte compte) {
        try {
            Connection con = DbConnection.getConnection();
            String sql = "UPDATE comptes SET solde = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, compte.getSolde());
            ps.setInt(2, compte.getId());
            ps.executeUpdate();
            System.out.println("[DB] Solde mis à jour pour le compte : " + compte.getRib());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
 // Méthode CRITIQUE pour l'ATM : Récupérer un compte précis via son ID
    public Compte getCompteById(int id) {
        Compte compte = null;
        try {
            Connection con = DbConnection.getConnection();
            String sql = "SELECT * FROM comptes WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String type = rs.getString("type_compte");
                String rib = rs.getString("rib");
                double solde = rs.getDouble("solde");
                
                // On recrée l'objet correctement selon son type
                if ("COURANT".equals(type)) {
                    compte = new com.bank.model.CompteCourant(rib, solde, null, rs.getDouble("decouvert_autorise"));
                } else {
                    compte = new com.bank.model.CompteEpargne(rib, solde, null, rs.getDouble("taux_interet"));
                }
                compte.setId(id);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return compte;
    }
    

    public List<Compte> getAllComptes() {
        List<Compte> list = new ArrayList<>();
        try {
            Connection con = DbConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM comptes");
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
            	String type = rs.getString("type_compte");
                 Compte c;
                 if("COURANT".equals(type)) 
                     c = new CompteCourant(rs.getString("rib"), rs.getDouble("solde"), null, rs.getDouble("decouvert_autorise"));
                 else 
                     c = new CompteEpargne(rs.getString("rib"), rs.getDouble("solde"), null, rs.getDouble("taux_interet"));
                 
                 c.setId(rs.getInt("id"));
                 list.add(c);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    
    public Compte getCompteByRib(String rib) {
        Compte compte = null;
        try {
            Connection con = DbConnection.getConnection();
            String sql = "SELECT * FROM comptes WHERE rib = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, rib);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String type = rs.getString("type_compte");
                double solde = rs.getDouble("solde");
                
                if ("COURANT".equals(type)) {
                    compte = new com.bank.model.CompteCourant(rib, solde, null, rs.getDouble("decouvert_autorise"));
                } else {
                    compte = new com.bank.model.CompteEpargne(rib, solde, null, rs.getDouble("taux_interet"));
                }
                compte.setId(rs.getInt("id"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return compte;
    }
}