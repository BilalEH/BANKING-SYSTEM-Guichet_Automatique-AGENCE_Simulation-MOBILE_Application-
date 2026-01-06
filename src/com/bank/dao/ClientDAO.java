package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.bank.model.Client;
import com.bank.model.RoleEnum;

public class ClientDAO {

    // Méthode pour vérifier le Login (Retourne un objet Client si c'est bon, sinon null)
    public Client seConnecter(String email, String password) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Client client = null;

        try {
            con = DbConnection.getConnection();
            
            // 1. On vérifie d'abord dans la table 'utilisateurs' ET 'clients' (Jointure)
            String sql = "SELECT u.id, u.nom, u.prenom, u.role, c.email, c.telephone " +
                         "FROM utilisateurs u " +
                         "JOIN clients c ON u.id = c.id " +
                         "WHERE c.email = ? AND u.mot_de_passe = ?";
            
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            
            rs = ps.executeQuery();

            // 2. Si on trouve une ligne, ça veut dire Login Success
            if (rs.next()) {
                client = new Client();
                client.setId(rs.getInt("id"));
                client.setNom(rs.getString("nom"));
                client.setPrenom(rs.getString("prenom"));
                client.setEmail(rs.getString("email"));
                client.setTelephone(rs.getString("telephone"));
                
                // Convertir String -> Enum
                String roleStr = rs.getString("role");
                client.setRole(RoleEnum.valueOf(roleStr));
                
                System.out.println("[INFO] Login réussi pour: " + client.getNom());
            } else {
                System.out.println("[WARN] Echec de connexion: Email ou mot de passe incorrect.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        // Ma kan-sddouch connexion hna hit DbConnection singleton (bax tb9a mftouha)
        return client;
    }
    
    public void updatePassword(Client client, String newPassword) {
        try {
            Connection con = DbConnection.getConnection();
            // On met à jour la table 'utilisateurs' car c'est là qu'est le mot de passe
            String sql = "UPDATE utilisateurs SET mot_de_passe = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, newPassword);
            ps.setInt(2, client.getId());
            
            int row = ps.executeUpdate();
            if (row > 0) {
                System.out.println("✅ Mot de passe changé avec succès !");
                client.setMotDePasse(newPassword); // Update l'objet local aussi
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}