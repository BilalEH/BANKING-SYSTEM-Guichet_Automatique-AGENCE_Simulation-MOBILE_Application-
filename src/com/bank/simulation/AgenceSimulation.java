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
    
    public static boolean EN_PANNE = false; 
    public static int CLIENTS_SERVIS = 0;
    public static double MONTANT_TOTAL_ECHANGE = 0;

    private Thread generateurClients;

    public void demarrerSimulation() {
        if (agenceOuverte) return;
        agenceOuverte = true;
        EN_PANNE = false;
        
        List<Compte> comptesReels = compteDAO.getAllComptes();
        if (comptesReels.size() < 2) {
            System.out.println("⚠️ Il faut au moins 2 comptes en banque pour la simulation !");
            return;
        }

        // 1. Lancer les Guichetiers
        ajouterGuichetier("Ahmed");
        ajouterGuichetier("Fatima");

        // 2. Lancer le Moniteur (DAEMON THREAD)
        lancerMoniteurStats();

        // 3. Lancer le Générateur de Clients
        generateurClients = new Thread(() -> {
            int idCounter = 1;
            Random rand = new Random();
            while (agenceOuverte) {
                try {
                    Thread.sleep(rand.nextInt(3000) + 2000);
                    
                    // Génération aléatoire d'opération
                    TypeOperation type = TypeOperation.values()[rand.nextInt(3)]; // RETRAIT, VERSEMENT, VIREMENT
                    double montant = (rand.nextInt(10) + 1) * 100;
                    
                    Compte c1 = comptesReels.get(rand.nextInt(comptesReels.size()));
                    TacheClient tache = new TacheClient(idCounter++, type, montant);
                    tache.setCompteSource(c1);

                    if (type == TypeOperation.VIREMENT) {
                        Compte c2;
                        do { c2 = comptesReels.get(rand.nextInt(comptesReels.size())); } while (c2.getId() == c1.getId());
                        tache.setCompteDestination(c2);
                    }
                    
                    ajouterAuFile(tache);
                    
                } catch (InterruptedException e) { break; }
            }
        });
        generateurClients.start();
    }

    // Le Thread Espion (Daemon)
    private void lancerMoniteurStats() {
        Thread monitor = new Thread(() -> {
            while (agenceOuverte) {
                try {
                    Thread.sleep(5000); // Check every 5s
                    if (!EN_PANNE) {
                        System.out.println("\n📊 [AUTO-LOG] Performance: " + CLIENTS_SERVIS + " servis | " + fileAttente.size() + " en attente.");
                        System.out.print("👉 ORDRE : ");
                    }
                } catch (InterruptedException e) { break; }
            }
        });
        monitor.setDaemon(true); // Meurt quand l'app s'arrête
        monitor.start();
    }

    public void ajouterGuichetier(String nom) {
        Guichetier g = new Guichetier(nom, fileAttente);
        guichetiers.add(g);
        g.start();
        System.out.println("\t📢 Recrutement: " + nom);
    }

    public void licencierGuichetier() {
        if (!guichetiers.isEmpty()) {
            Guichetier g = guichetiers.remove(guichetiers.size() - 1);
            g.arreterTravail();
            System.out.println("\t🚫 Licenciement: " + g.getNomGuichetier());
        }
    }

    public void arreterSimulation() {
        agenceOuverte = false;
        for (Guichetier g : guichetiers) g.arreterTravail();
        if (generateurClients != null) generateurClients.interrupt();
    }
    
    public void togglePanne() {
        EN_PANNE = !EN_PANNE;
        if (EN_PANNE) System.out.println("\t🛑 PANNE GÉNÉRALE !");
        else {
            System.out.println("\t✅ RÉPARÉ.");
            synchronized(fileAttente) { fileAttente.notifyAll(); }
        }
    }

    private void ajouterAuFile(TacheClient tache) {
        synchronized (fileAttente) {
            fileAttente.add(tache);
            System.out.println("\t👋 Client #" + tache.getIdClient() + " (" + tache.getTypeOperation() + ")");
            fileAttente.notify();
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
}