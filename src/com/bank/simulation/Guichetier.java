package com.bank.simulation;

import java.util.Queue;
import com.bank.model.TypeOperation;
import com.bank.service.BanqueService;

public class Guichetier extends Thread {
    
    private String nom;
    private Queue<TacheClient> fileAttente;
    private boolean enService = true;
    private BanqueService service = new BanqueService();

    // Note: On a enlevé 'compteCible' du constructeur car chaque client a son propre compte maintenant

    public Guichetier(String nom, Queue<TacheClient> file) {
        this.nom = nom;
        this.fileAttente = file;
    }
    
    public String getNomGuichetier() { return nom; } // Getter simple pour l'affichage

    @Override
    public void run() {
        System.out.println("\t\t🟢 [" + nom + "] Prêt à travailler !");
        
        while (enService) {
            try {
                // 1. GESTION DE LA PANNE (PAUSE)
                // Tant que l'agence est en panne, on dort
                while (AgenceSimulation.EN_PANNE) {
                    Thread.sleep(1000); 
                }

                TacheClient tache = null;

                // 2. RECUPERATION DU CLIENT (CRITIQUE)
                synchronized (fileAttente) {
                    if (!fileAttente.isEmpty()) {
                        tache = fileAttente.poll();
                    } else {
                        fileAttente.wait(); // Attendre un nouveau client
                    }
                }

                // 3. TRAITEMENT (Si on a trouvé un client et qu'il n'y a pas de panne soudaine)
                if (tache != null && !AgenceSimulation.EN_PANNE) {
                    traiterClient(tache);
                }

            } catch (InterruptedException e) {
                // Interruption propre (quand on ferme l'agence)
                break;
            }
        }
        System.out.println("\t\t🔴 [" + nom + "] Quitte son poste.");
    }

    private void traiterClient(TacheClient tache) {
        System.out.println("\t\t⚡ [" + nom + "] Sert Client #" + tache.getIdClient() + " (" + tache.getTypeOperation() + ")");
        
        try {
            // Simulation du temps de travail (3 sec)
            Thread.sleep(3000); 
            
            // Exécution réelle via le Service
            if (tache.getCompteCible() != null) {
                if (tache.getTypeOperation() == TypeOperation.RETRAIT) {
                    service.effectuerRetrait(tache.getCompteCible(), tache.getMontant());
                } else {
                    // On utilise verser directement sur l'objet compte (ou via service si tu as ajouté depot)
                    tache.getCompteCible().verser(tache.getMontant());
                    // Note: Idéalement il faut update la DB ici pour le versement aussi
                    // service.effectuerVersement(tache.getCompteCible(), tache.getMontant());
                }
                
                // MISE A JOUR DES STATS GLOBALES
                AgenceSimulation.CLIENTS_SERVIS++;
                AgenceSimulation.MONTANT_TOTAL_ECHANGE += tache.getMontant();
                
                System.out.println("\t\t✅ [" + nom + "] A terminé avec Client #" + tache.getIdClient());
            } else {
                System.out.println("\t\t❌ [" + nom + "] Erreur: Client sans compte bancaire !");
            }
            
        } catch (Exception e) {
            System.err.println("\t\t⚠️ [" + nom + "] Problème transaction: " + e.getMessage());
        }
    }

    public void arreterTravail() {
        this.enService = false;
        this.interrupt(); // Réveiller le thread s'il dort pour qu'il s'arrête
    }
}