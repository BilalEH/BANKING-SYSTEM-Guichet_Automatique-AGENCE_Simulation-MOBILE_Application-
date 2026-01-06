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
    private CompteDAO compteDAO = new CompteDAO(); // باش نجيبو حسابات حقيقية
    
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

        // نجيبو الحسابات الحقيقية من DB باش نخدمو عليهم
        List<Compte> comptesReels = compteDAO.getAllComptes();
        if (comptesReels.isEmpty()) {
            System.out.println("⚠️ [ERREUR] Aucun compte en banque pour simuler !");
            return;
        }

        // Démarrage initial (2 employés)
        ajouterGuichetier("Ahmed");
        ajouterGuichetier("Fatima");

        // Thread Generateur (Le Monde)
        generateurClients = new Thread(() -> {
            int idCounter = 1;
            Random rand = new Random();
            while (agenceOuverte) {
                try {
                    Thread.sleep(rand.nextInt(4000) + 2000); // كل 2-6 ثواني كليان جديد
                    
                    TypeOperation type = rand.nextBoolean() ? TypeOperation.RETRAIT : TypeOperation.VERSEMENT;
                    double montant = (rand.nextInt(10) + 1) * 100; // 100 - 1000 DH
                    
                    // نختارو حساب عشوائي من لاباز
                    Compte compteRandom = comptesReels.get(rand.nextInt(comptesReels.size()));
                    
                    // نكرييو المهمة ونزيدو الحساب المستهدف فيها
                    TacheClient tache = new TacheClient(idCounter++, type, montant);
                    // *ملاحظة:* خصك تزيد Champ 'compteCible' في TacheClient باش تخدم هاد اللقطة مزيان
                    // ولكن باش مانعقدوش، غنخليو Guichetier هو اللي يقرر الحساب (شوف التغيير في Guichetier لتحت)
                    
                    ajouterAuFile(tache, compteRandom);
                    
                } catch (InterruptedException e) { break; }
            }
        });
        generateurClients.start();
    }

    public void ajouterGuichetier(String nom) {
        // Guichetier دابا كياخد غير السمية والصف، الحساب غيجيبو من TacheClient
        Guichetier g = new Guichetier(nom, fileAttente);
        guichetiers.add(g);
        g.start();
        System.out.println("\t\t📢 [RH] Recrutement de : " + nom);
    }

    public void licencierGuichetier() {
        if (!guichetiers.isEmpty()) {
            // نحيدو آخر واحد تزاد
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