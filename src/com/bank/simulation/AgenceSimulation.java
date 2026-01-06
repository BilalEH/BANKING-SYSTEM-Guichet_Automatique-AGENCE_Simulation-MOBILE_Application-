package com.bank.simulation;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import com.bank.dao.CompteDAO;
import com.bank.model.Compte;
import com.bank.model.TypeOperation;

public class AgenceSimulation {
    
    private Queue<TacheClient> fileAttente = new LinkedList<>();
    private List<Guichetier> guichetiers = new ArrayList<>();
    private boolean agenceOuverte = false;
    private CompteDAO compteDAO = new CompteDAO();
    // Stats Globales
    public static boolean EN_PANNE = false; 
    public static int CLIENTS_SERVIS = 0;
    public static double MONTANT_TOTAL_ECHANGE = 0;

    private Thread generateurClients;

    public void demarrerSimulation() {
        if (agenceOuverte) return;
        agenceOuverte = true;
        EN_PANNE = false;
        CLIENTS_SERVIS = 0;
        MONTANT_TOTAL_ECHANGE = 0;
        List<Compte> comptesReels = compteDAO.getAllComptes();
        if (comptesReels.isEmpty()) {
            System.out.println("⚠️ [ERREUR] Aucun compte en banque pour simuler !");
            return;
        }

        // Démarrage initial (2 employés)
        ajouterGuichetier("Ahmed");
        ajouterGuichetier("Ilyas");

        // Thread Generateur (Le Monde)
        generateurClients = new Thread(() -> {
            int idCounter = 1;
            Random rand = new Random();
            while (agenceOuverte) {
                try {
                    Thread.sleep(rand.nextInt(3000) + 1000);

                    int opChoice = rand.nextInt(3);
                    TypeOperation type = opChoice == 0 ? TypeOperation.RETRAIT : 
                                         (opChoice == 1 ? TypeOperation.VERSEMENT : TypeOperation.VIREMENT);
                    
                    double montant = (rand.nextInt(10) + 1) * 100;
                    Compte c1 = comptesReels.get(rand.nextInt(comptesReels.size()));
                    
                    TacheClient tache = new TacheClient(idCounter++, type, montant);
                    tache.setCompteSource(c1);

                    if (type == TypeOperation.VIREMENT) {
                        Compte c2;
                        do {
                            c2 = comptesReels.get(rand.nextInt(comptesReels.size()));
                        } while (c2.getId() == c1.getId());
                        tache.setCompteDestination(c2);
                    }
                    
                    ajouterAuFile(tache, c1); // Note: Update ajouterAuFile to print type

                } catch (InterruptedException e) { break; }
            }
        });
        generateurClients.start();
    }

    public void ajouterGuichetier(String nom) {
        Guichetier g = new Guichetier(nom, fileAttente);
        guichetiers.add(g);
        g.start();
        System.out.println("\t\t📢 [RH] Recrutement de : " + nom);
    }

    public void licencierGuichetier() {
        if (!guichetiers.isEmpty()) {
            Guichetier g = guichetiers.remove(guichetiers.size() - 1);
            g.arreterTravail();
            System.out.println("\t\t🚫 [RH] Licenciement de : " + g.getNomGuichetier());
        } else {
            System.out.println("\t\t⚠️ Aucun guichetier à virer !");
        }
    }

    public void arreterSimulation() {
        agenceOuverte = false;
        for (Guichetier g : guichetiers) g.arreterTravail();
        if (generateurClients != null) generateurClients.interrupt();
    }
    
    public void togglePanne() {
        EN_PANNE = !EN_PANNE;
        if (EN_PANNE) System.out.println("\t\t🛑 [URGENT] PANNE GÉNÉRALE DÉCLENCHÉE !");
        else {
            System.out.println("\t\t✅ [FIX] SYSTÈME RÉPARÉ.");
            synchronized(fileAttente) { fileAttente.notifyAll(); }
        }
    }
    
    public void afficherStats() {
        System.out.println("\n📊 --- STATISTIQUES LIVE ---");
        System.out.println("   👥 Clients servis : " + CLIENTS_SERVIS);
        System.out.println("   ⏳ File d'attente : " + fileAttente.size());
        System.out.println("   💰 Volume échangé : " + MONTANT_TOTAL_ECHANGE + " DH");
        System.out.println("   👷 Guichetiers actifs : " + guichetiers.size());
        System.out.println("---------------------------\n");
    }

    private void ajouterAuFile(TacheClient tache, Compte c) {
        synchronized (fileAttente) {
            tache.setCompteCible(c); // خاصك تزيد هاد Setter في TacheClient
            fileAttente.add(tache);
            // كنستعملو Tabulation \t باش نبعدو اللوج على الموني
            System.out.println("\t👋 [ACCUEIL] Client #" + tache.getIdClient() + " (Compte ID:" + c.getId() + ")");
            fileAttente.notify();
        }
    }
}