package com.bank.simulation;

import java.util.Queue;
import com.bank.model.TypeOperation;
import com.bank.service.BanqueService;

public class Guichetier extends Thread {
    
    private String nom;
    private Queue<TacheClient> fileAttente;
    private boolean enService = true;
    private BanqueService service = new BanqueService();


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
                // 1. GESTION DE LA PANNE
                while (AgenceSimulation.EN_PANNE) {
                    Thread.sleep(1000); 
                }

                TacheClient tache = null;

                // 2. RECUPERATION DU CLIENT (CRITIQUE)
                synchronized (fileAttente) {
                    if (!fileAttente.isEmpty()) {
                        tache = fileAttente.poll();
                    } else {
                        fileAttente.wait();
                    }
                }

                // 3. TRAITEMENT
                if (tache != null && !AgenceSimulation.EN_PANNE) {
                    traiterClient(tache);
                }

            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("\t\t🔴 [" + nom + "] Quitte son poste.");
    }

    private void traiterClient(TacheClient tache) {
        System.out.println("\t\t⚡ [" + nom + "] Sert Client #" + tache.getIdClient() + " (" + tache.getTypeOperation() + ")");
        
        try {
            // temps de travail 3 sec
            Thread.sleep(3000); 
            
            // Exécution réelle via le Service
            if (tache.getCompteSource() != null) {
                if (tache.getTypeOperation() == TypeOperation.RETRAIT) {
                    service.effectuerRetrait(tache.getCompteSource(), tache.getMontant());
                    
                } else if (tache.getTypeOperation() == TypeOperation.VERSEMENT) {
                    tache.getCompteSource().verser(tache.getMontant());
                    
                } else if (tache.getTypeOperation() == TypeOperation.VIREMENT) {
                	if (tache.getCompteDestination() != null) {
                        service.effectuerVirement(tache.getCompteSource(), tache.getCompteDestination(), tache.getMontant());
                        System.out.println("\t\t🔀 [" + nom + "] Virement ID " + tache.getCompteSource().getId() + " -> " + tache.getCompteDestination().getId());
                    }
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
    }
}