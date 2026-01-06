package com.bank.service;

import com.bank.dao.CompteDAO;
import com.bank.dao.OperationDAO;
import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class BanqueService {
    
    private CompteDAO compteDAO = new CompteDAO();
    private OperationDAO operationDAO = new OperationDAO();

    // 1. Méthode RETRAIT (Transactionnelle)
    public void effectuerRetrait(Compte compte, double montant) {
        try {
            // A. Logic Métier (Vérification solde/découvert f Java)
            compte.retirer(montant); 
            
            // B. Mise à jour Database (Update Solde)
            compteDAO.updateSolde(compte);
            
            // C. Enregistrement Historique (Insert Log)
            operationDAO.enregistrerOperation(compte, TypeOperation.RETRAIT, montant);
            
            System.out.println("✅ Retrait effectué avec succès. Nouveau solde : " + compte.getSolde());
            
        } catch (Exception e) {
            System.err.println("❌ Erreur Retrait : " + e.getMessage());
        }
    }

    // 2. Méthode VIREMENT (De Compte A vers Compte B)
    public void effectuerVirement(Compte source, Compte destination, double montant) {
        try {
            System.out.println("🔄 Traitement du virement de " + montant + " DH...");
            
            // A. Retrait de la Source
            source.retirer(montant);
            
            // B. Ajout à la Destination
            destination.verser(montant);
            
            // C. Sauvegarde DB (Trés important : Sauvegarder les DEUX)
            compteDAO.updateSolde(source);
            compteDAO.updateSolde(destination);
            
            // D. Logs
            operationDAO.enregistrerOperation(source, TypeOperation.VIREMENT, montant);
            operationDAO.enregistrerOperation(destination, TypeOperation.VERSEMENT, montant);
            
            System.out.println("✅ Virement réussi !");
            
        } catch (Exception e) {
            System.err.println("❌ Echec du virement : " + e.getMessage());
        }
    }
}