package com.bank.main;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import com.bank.dao.*;
import com.bank.model.*;
import com.bank.service.BanqueService;
import com.bank.simulation.AgenceSimulation;

public class MainApp {
    
    private static Scanner scanner = new Scanner(System.in);
    private static ClientDAO clientDAO = new ClientDAO();
    private static CompteDAO compteDAO = new CompteDAO();
    private static BanqueService banqueService = new BanqueService();
    
    // Session Active
    private static Client clientConnecte = null;

    public static void main(String[] args) {
        // Fix UTF-8
        try { System.setOut(new PrintStream(System.out, true, "UTF-8")); } catch (Exception e) {}

        while (true) {
            afficherMenuGlobal();
        }
    }

    // ==========================================
    //      MENU PRINCIPAL
    // ==========================================
    private static void afficherMenuGlobal() {
        System.out.println("\n=========================================");
        System.out.println("      🏦 BANKING SYSTEM - MAIN MENU");
        System.out.println("=========================================");
        System.out.println("1. [MOBILE] Application Client");
        System.out.println("2. [AGENCE] Simulation (Admin/Director)");
        System.out.println("3. [ATM]    Guichet Automatique");
        System.out.println("4. Exit");
        System.out.println("=========================================");
        System.out.print("> Choix : ");

        String choix = scanner.nextLine();

        switch (choix) {
            case "1": flowApplicationMobile(); break;
            case "2": flowSimulationAgence(); break;
            case "3": flowATM(); break;
            case "4": System.exit(0); break;
            default: System.out.println("Choix invalide.");
        }
    }

    // ==========================================
    //      PARTIE 1 : ATM (REALISTE)
    // ==========================================
    private static void flowATM() {
        System.out.println("\n------------------------------------");
        System.out.println("       🏧  GUICHET AUTOMATIQUE      ");
        System.out.println("------------------------------------");
        System.out.println("[ECRAN] Bonjour. Veuillez insérer votre carte.");
        System.out.print("👉 (Entrez Numéro Carte) : ");
        String num = scanner.nextLine();
        
        simulerChargement("Lecture de la puce", 2000);
        
        System.out.print("[ECRAN] Entrez votre code PIN : ");
        String pin = scanner.nextLine();

        simulerChargement("Vérification auprès de la banque", 1500);

        Compte compteCible = authentifierCarte(num, pin);

        if (compteCible != null) {
            boolean atm = true;
            while(atm) {
                System.out.println("\n--- MENU ATM ---");
                System.out.println("1. Retrait Rapide (200 DH)");
                System.out.println("2. Retrait Autre Montant");
                System.out.println("3. Consulter Solde");
                System.out.println("0. Récupérer Carte (Quitter)");
                System.out.print("> Choix : ");
                String c = scanner.nextLine();
                
                switch(c) {
                    case "1":
                        processRetraitATM(compteCible, 200);
                        break;
                    case "2":
                        System.out.print("Entrez le montant (Multiple de 100) : ");
                        try {
                            double mont = Double.parseDouble(scanner.nextLine());
                            if(mont % 100 != 0) System.out.println("❌ Uniquement billets de 100 et 200.");
                            else processRetraitATM(compteCible, mont);
                        } catch(Exception e) { System.out.println("❌ Erreur saisie."); }
                        break;
                    case "3":
                        simulerChargement("Récupération du solde", 1000);
                        System.out.println("💵 Votre Solde : " + compteCible.getSolde() + " DH");
                        break;
                    case "0":
                        System.out.println("⏳ Veuillez patienter...");
                        try { Thread.sleep(1000); } catch(Exception e){}
                        System.out.println("💳 [ACTION] Veuillez récupérer votre carte.");
                        System.out.println("👋 Merci de votre visite.");
                        atm = false;
                        break;
                    default: System.out.println("Option indisponible.");
                }
            }
        } else {
            System.out.println("❌ Carte invalide ou PIN incorrect. Carte avalée !");
        }
    }

    private static void processRetraitATM(Compte c, double montant) {
        simulerChargement("Traitement de la transaction", 2500);
        
        try {
            banqueService.effectuerRetrait(c, montant);
            
            System.out.println("🔊 [SON] Bruit des billets... (Trrr Trrr)");
            try { Thread.sleep(1500); } catch(Exception e){}
            System.out.println("💵 [ACTION] Veuillez prendre vos billets (" + montant + " DH).");
            
            System.out.print("📄 Voulez-vous un ticket ? (O/N) : ");
            String ticket = scanner.nextLine();
            if(ticket.equalsIgnoreCase("O")) {
                System.out.println("🖨️ Impression en cours...");
                try { Thread.sleep(1000); } catch(Exception e){}
                System.out.println("--------------- TICKET ---------------");
                System.out.println(" Date: " + new java.util.Date());
                System.out.println(" Montant Retiré: " + montant + " DH");
                System.out.println(" Solde Restant: " + c.getSolde() + " DH");
                System.out.println("--------------------------------------");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Transaction Refusée : " + e.getMessage());
        }
    }

    private static void simulerChargement(String message, int ms) {
        System.out.print("⏳ " + message + " ");
        try {
            for(int i=0; i<3; i++) {
                Thread.sleep(ms / 3);
                System.out.print(".");
            }
            System.out.println();
        } catch(Exception e){}
    }

    // ==========================================
    //      PARTIE 2 : SIMULATION AGENCE (ADMIN)
    // ==========================================
    private static void flowSimulationAgence() {
        if (clientConnecte == null) {
            System.out.println("🔄 Connexion Auto Admin...");
            clientConnecte = clientDAO.seConnecter("bilal@emsi.ma", "bilal123"); 
            if(clientConnecte == null) { System.out.println("❌ Erreur Admin."); return; }
        }

        System.out.println("\n--- 🏢 AGENCE VIRTUELLE ---");
        System.out.println("NOTE: Les logs de l'agence s'afficheront avec un décalage (Tabs).");
        
        // --- 🛑 التغيير كاين هنا (حيدنا clientConnecte من القوسين) ---
        AgenceSimulation agence = new AgenceSimulation(); 
        agence.demarrerSimulation();

        boolean simActive = true;
        while (simActive) {
            System.out.println("\n▓▓▓▓▓ COMMANDES DIRECTEUR ▓▓▓▓▓");
            System.out.println(" [1] ➕ Recruter Guichetier");
            System.out.println(" [2] ➖ Licencier (Virer le dernier)");
            System.out.println(" [3] ⚠️ Simuler Panne / Réparer");
            System.out.println(" [4] 📊 Voir Statistiques Détaillées");
            System.out.println(" [0] 🛑 STOP Simulation");
            System.out.println("▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓");
            System.out.print("👉 VOTRE ORDRE : ");
            
            String ordre = scanner.nextLine();
            switch (ordre) {
                case "1":
                    System.out.print(">> Nom du Guichetier : ");
                    String nom = scanner.nextLine();
                    if(!nom.isEmpty()) agence.ajouterGuichetier(nom);
                    break;
                case "2": agence.licencierGuichetier(); break;
                case "3": agence.togglePanne(); break;
                case "4": agence.afficherStats(); break;
                case "0": agence.arreterSimulation(); simActive = false; break;
                default: break;
            }
        }
    }

    // ==========================================
    //      PARTIE 3 : MOBILE APP
    // ==========================================
    private static void flowApplicationMobile() {
        System.out.println("\n📱 --- MOBILE APP LOGIN ---");
        System.out.print("📧 Email : "); String email = scanner.nextLine();
        System.out.print("🔑 Mot de passe : "); String pass = scanner.nextLine();
        
        clientConnecte = clientDAO.seConnecter(email, pass);
        if(clientConnecte == null) { System.out.println("❌ Login Incorrect."); return; }
        
        boolean session = true;
        while(session) {
            System.out.println("\n--- 👤 Bienvenue " + clientConnecte.getPrenom() + " ---");
            System.out.println("1. Mes Comptes & Solde");
            System.out.println("2. Simulation de Crédit ❓");
            System.out.println("0. Logout");
            System.out.print("> Choix : ");
            String ch = scanner.nextLine();
            
            if(ch.equals("1")) {
                clientConnecte.setComptes(compteDAO.getComptesByClient(clientConnecte));
                for(Compte c : clientConnecte.getComptes()) System.out.println(c);
            } else if(ch.equals("2")) {
                System.out.println("\nℹ️ [INFO] Simulation de Crédit (Calculatrice).");
                simulerCredit();
            } else if(ch.equals("0")) session = false;
        }
    }
    
    // --- Helpers ---
    
    private static Compte authentifierCarte(String num, String pin) {
        try {
            Connection con = DbConnection.getConnection();
            String sql = "SELECT compte_id FROM cartes WHERE numero_carte=? AND code_pin=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, num);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return compteDAO.getCompteById(rs.getInt("compte_id"));
        } catch (Exception e) {}
        return null;
    }
    
     private static void simulerCredit() {
        try {
            System.out.print("Salaire Mensuel (DH) : ");
            double salaire = Double.parseDouble(scanner.nextLine());
            System.out.print("Montant Crédit (DH) : ");
            double montant = Double.parseDouble(scanner.nextLine());
            System.out.print("Durée (Mois) : ");
            int mois = Integer.parseInt(scanner.nextLine());

            double mens = montant / mois;
            double taux = (mens / salaire) * 100;
            
            System.out.println(">> Mensualité : " + (int)mens + " DH");
            System.out.println(">> Taux endettement : " + (int)taux + "%");
            
            if (taux <= 33) System.out.println("✅ CRÉDIT APPROUVÉ");
            else System.out.println("❌ CRÉDIT REFUSÉ (>33%)");
        } catch(Exception e) { System.out.println("Erreur saisie."); }
    }
}