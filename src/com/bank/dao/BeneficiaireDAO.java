package com.bank.dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.bank.model.Beneficiaire;

public class BeneficiaireDAO {
    public void ajouterBeneficiaire(Beneficiaire b) {
        try {
            Connection con = DbConnection.getConnection();
            String sql = "INSERT INTO beneficiaires (nom, rib, client_id) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, b.getNom());
            ps.setString(2, b.getRib());
            ps.setInt(3, b.getClientId());
            ps.executeUpdate();
            System.out.println("✅ Bénéficiaire ajouté !");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Beneficiaire> getBeneficiairesByClient(int clientId) {
        List<Beneficiaire> liste = new ArrayList<>();
        try {
            Connection con = DbConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM beneficiaires WHERE client_id = ?");
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Beneficiaire(rs.getInt("id"), rs.getString("nom"), rs.getString("rib"), clientId));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return liste;
    }
}