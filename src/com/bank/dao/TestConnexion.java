package com.bank.dao;

import java.util.List;
import com.bank.model.Client;
import com.bank.model.Compte;
import com.bank.service.BanqueService; // Import Service

public class TestConnexion {

    public static void main(String[] args) {
        // ... (Keep login part) ...
        ClientDAO clientDAO = new ClientDAO();
        CompteDAO compteDAO = new CompteDAO();
        Client c = clientDAO.seConnecter("bilal@emsi.ma", "bilal123");

        if (c != null) {
            List<Compte> mesComptes = compteDAO.getComptesByClient(c);
            
            if (mesComptes.size() >= 2) {
                // On suppose que : Index 0 = Courant, Index 1 = Epargne (selon ton affichage précédent)
                // Ou on peut filtrer par type, mais pour le test on prend direct
                Compte compteCourant = mesComptes.get(0); 
                Compte compteEpargne = mesComptes.get(1);

                System.out.println("\n--- Avant Virement ---");
                System.out.println("Courant : " + compteCourant.getSolde());
                System.out.println("Epargne : " + compteEpargne.getSolde());

                // --- TEST VIREMENT ---
                BanqueService service = new BanqueService();
                // On vire 1000 DH de l'Epargne vers le Courant
//                service.effectuerVirement(compteEpargne, compteCourant, 1000.0);

                System.out.println("\n--- Après Virement ---");
                System.out.println("Courant : " + compteCourant.getSolde()); // Doit augmenter
                System.out.println("Epargne : " + compteEpargne.getSolde()); // Doit diminuer
            }
        }
    }
}