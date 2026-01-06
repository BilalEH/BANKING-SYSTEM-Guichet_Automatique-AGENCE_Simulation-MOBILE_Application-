package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class OperationDAO {

    // Méthode pour enregistrer une opération dans l'historique
    public void enregistrerOperation(Compte compte, TypeOperation type, double montant) {
        try {
            Connection con = DbConnection.getConnection();
            
            // Requete d'insertion
            String sql = "INSERT INTO operations (montant, type_op, compte_id, date_operation) VALUES (?, ?, ?, NOW())";
            
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, montant);
            ps.setString(2, type.toString()); // Convertir Enum en String ('RETRAIT', etc.)
            ps.setInt(3, compte.getId());
            
            ps.executeUpdate();
            
            System.out.println("[LOG] Opération enregistrée : " + type + " de " + montant + " DH");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void afficherHistorique(int compteId) {
        try {
            Connection con = DbConnection.getConnection();
            String sql = "SELECT * FROM operations WHERE compte_id = ? ORDER BY date_operation DESC LIMIT 10";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, compteId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n📜 --- RELEVÉ DES DERNIÈRES OPÉRATIONS ---");
            System.out.println(String.format("%-20s | %-15s | %-10s", "DATE", "TYPE", "MONTANT"));
            System.out.println("-------------------------------------------------------");
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(String.format("%-20s | %-15s | %-10s DH", 
                    rs.getString("date_operation"), 
                    rs.getString("type_op"), 
                    rs.getString("montant")));
            }
            
            if(!found) System.out.println("   (Aucune opération enregistrée)");
            System.out.println("-------------------------------------------------------\n");
            
        } catch (Exception e) { e.printStackTrace(); }
    }
}