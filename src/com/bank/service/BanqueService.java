package com.bank.service;

import com.bank.dao.CompteDAO;
import com.bank.dao.OperationDAO;
import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class BanqueService {
    
    private CompteDAO compteDAO = new CompteDAO();
    private OperationDAO operationDAO = new OperationDAO();

    // 1. RETRAIT SYNCHRONISÉ (Base)
    public void effectuerRetrait(Compte compte, double montant) throws Exception {
        // On verrouille l'objet compte pour qu'un seul thread puisse le modifier à la fois
        synchronized (compte) {
            System.out.println("🔒 [Lock] Verrouillage du compte " + compte.getRib());
            if (compte.getSolde() + getDecouvert(compte) >= montant) {
                compte.retirer(montant);
                compteDAO.updateSolde(compte);
                operationDAO.enregistrerOperation(compte, TypeOperation.RETRAIT, montant);
            } else {
                throw new Exception("Solde insuffisant !");
            }
        }
    }

    // 2. VIREMENT SÉCURISÉ (ANTI-DEADLOCK) - NIVEAU EXPERT 🏆
    public void effectuerVirement(Compte de, Compte vers, double montant) throws Exception {
        
        // --- ALGORITHME DE LOCK ORDERING ---
        // Pour éviter le Deadlock (Interblocage), on doit toujours verrouiller
        // les comptes dans le même ordre (du plus petit ID au plus grand).
        Compte lock1 = de.getId() < vers.getId() ? de : vers;
        Compte lock2 = de.getId() < vers.getId() ? vers : de;

        System.out.println("🔄 [Thread] Tentative de virement sécurisé...");

        synchronized (lock1) {
            System.out.println("🔒 [Lock 1] Compte ID " + lock1.getId() + " verrouillé.");
            
            // Simulation de latence pour provoquer des collisions (si pas sécurisé)
            try { Thread.sleep(50); } catch (InterruptedException e) {}

            synchronized (lock2) {
                System.out.println("🔒 [Lock 2] Compte ID " + lock2.getId() + " verrouillé. Zone Critique atteinte.");
                
                // Zone Critique : On possède les deux verrous
                if (de.getSolde() + getDecouvert(de) >= montant) {
                    de.retirer(montant);
                    vers.verser(montant);

                    // Mise à jour Base de Données
                    compteDAO.updateSolde(de);
                    compteDAO.updateSolde(vers);

                    // Historisation
                    operationDAO.enregistrerOperation(de, TypeOperation.VIREMENT, montant);
                    operationDAO.enregistrerOperation(vers, TypeOperation.VERSEMENT, montant);
                    
                    System.out.println("✅ [Succès] Virement terminé. Verrous relâchés.");
                } else {
                    throw new Exception("Solde insuffisant pour le virement");
                }
            }
        }
    }
    
    // Helper pour récupérer le découvert si c'est un compte courant
    private double getDecouvert(Compte c) {
        if (c instanceof com.bank.model.CompteCourant) {
            return ((com.bank.model.CompteCourant) c).getDecouvertAutorise();
        }
        return 0;
    }
}