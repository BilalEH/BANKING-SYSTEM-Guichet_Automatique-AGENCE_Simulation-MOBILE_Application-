package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.bank.model.Beneficiaire;

public class BeneficiaireDAO {

    // Method 1: Ajouter
    public void ajouterBeneficiaire(int clientId, String nom, String rib) {
        try {
            Connection con = DbConnection.getConnection();
            String sql = "INSERT INTO beneficiaires (nom, rib, client_id) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nom);
            ps.setString(2, rib);
            ps.setInt(3, clientId);
            ps.executeUpdate();
            System.out.println("✅ Bénéficiaire ajouté : " + nom);
        } catch (Exception e) {
            System.out.println("❌ Erreur ajout : " + e.getMessage());
        }
    }

    // Method 2: Afficher seulement (Void)
    public void listerBeneficiaires(int clientId) {
        List<Beneficiaire> list = getBeneficiairesByClient(clientId);
        
        System.out.println("\n👥 --- MES BÉNÉFICIAIRES ---");
        if (list.isEmpty()) {
            System.out.println("   (Aucun bénéficiaire)");
        } else {
            for (Beneficiaire b : list) {
                System.out.println(" - " + b.getNom() + " (RIB: " + b.getRib() + ")");
            }
        }
        System.out.println("-----------------------------\n");
    }

    // Method 3: HADI HIYA LI KANT NAQSA (Retourne une Liste pour le Virement)
    public List<Beneficiaire> getBeneficiairesByClient(int clientId) {
        List<Beneficiaire> list = new ArrayList<>();
        try {
            Connection con = DbConnection.getConnection();
            String sql = "SELECT * FROM beneficiaires WHERE client_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                // Hna kan-creiw l-objet Beneficiaire mn Database
                Beneficiaire b = new Beneficiaire(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("rib"),
                    clientId
                );
                list.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}