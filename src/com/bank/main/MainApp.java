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
    
    // Outils Globaux
    private static Scanner scanner = new Scanner(System.in);
    private static ClientDAO clientDAO = new ClientDAO();
    private static CompteDAO compteDAO = new CompteDAO();
    private static BanqueService banqueService = new BanqueService();
    private static OperationDAO operationDAO = new OperationDAO();
    private static BeneficiaireDAO beneficiaireDAO = new BeneficiaireDAO();
    
    private static Client clientConnecte = null;

    public static void main(String[] args) {
        try { System.setOut(new PrintStream(System.out, true, "UTF-8")); } catch (Exception e) {}

        while (true) {
            afficherMenuGlobal();
        }
    }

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
            case "4": System.out.println("Arrêt du système."); System.exit(0); break;
            default: System.out.println("❌ Choix invalide.");
        }
    }

    // --- PARTIE MOBILE (STREAMS INTEGRATED) ---
    private static void flowApplicationMobile() {
        System.out.println("\n📱 --- MOBILE APP LOGIN ---");
        System.out.print("📧 Email : "); String email = scanner.nextLine();
        System.out.print("🔑 Mot de passe : "); String pass = scanner.nextLine();
        
        clientConnecte = clientDAO.seConnecter(email, pass);
        
        if(clientConnecte == null) { System.out.println("❌ Login Incorrect."); return; }
        
        boolean session = true;
        while(session) {
            clientConnecte.setComptes(compteDAO.getComptesByClient(clientConnecte));
            
            // UTILISATION DE STREAM POUR LE CALCUL DU SOLDE GLOBAL
            double soldeTotal = clientConnecte.getComptes().stream()
                                    .mapToDouble(Compte::getSolde)
                                    .sum();
            
            System.out.println("\n-------------------------------------------");
            System.out.println("👤 ESPACE CLIENT : " + clientConnecte.getPrenom() + " " + clientConnecte.getNom());
            System.out.println("💰 PATRIMOINE (Stream Calc): " + soldeTotal + " DH");
            System.out.println("-------------------------------------------");
            System.out.println("1. 💰 Mes Comptes");
            System.out.println("2. 📜 Historique");
            System.out.println("3. 👥 Bénéficiaires");
            System.out.println("4. 🔄 Virement");
            System.out.println("5. ⚙️ Sécurité");
            System.out.println("6. 🧮 Simulation Crédit");
            System.out.println("0. 🚪 Logout");
            System.out.print("> Choix : ");
            
            String ch = scanner.nextLine();
            switch(ch) {
                case "1": 
                    // UTILISATION DE STREAM POUR L'AFFICHAGE
                    if(clientConnecte.getComptes().isEmpty()) System.out.println("Aucun compte.");
                    else clientConnecte.getComptes().forEach(System.out::println);
                    break;
                case "2": 
                    clientConnecte.getComptes().stream().findFirst().ifPresent(c -> operationDAO.afficherHistorique(c.getId()));
                    break;
                case "3": 
                    System.out.println("1.Liste 2.Ajout");
                    if(scanner.nextLine().equals("1")) beneficiaireDAO.listerBeneficiaires(clientConnecte.getId());
                    else {
                        System.out.print("Nom:");String n=scanner.nextLine();
                        System.out.print("Rib:");String r=scanner.nextLine();
                        beneficiaireDAO.ajouterBeneficiaire(clientConnecte.getId(),n,r);
                    }
                    break;
                case "4": menuVirement(); break;
                case "5": 
                    System.out.print("Nouveau Pass:"); 
                    clientDAO.updatePassword(clientConnecte, scanner.nextLine());
                    break;
                case "6": simulerCredit(); break;
                case "0": session=false; clientConnecte=null; break;
            }
        }
    }

    private static void menuVirement() {
        if (clientConnecte.getComptes().isEmpty()) { System.out.println("Aucun compte source."); return; }
        
        System.out.println("\n--- 📤 COMPTE SOURCE ---");
        java.util.stream.IntStream.range(0, clientConnecte.getComptes().size())
            .forEach(i -> System.out.println((i+1) + ". " + clientConnecte.getComptes().get(i)));
            
        System.out.print("Choix: ");
        int srcIdx = Integer.parseInt(scanner.nextLine()) - 1;
        Compte src = clientConnecte.getComptes().get(srcIdx);

        System.out.println("1. Interne  2. Externe (Bénéficiaire)");
        String type = scanner.nextLine();
        Compte dst = null;

        if(type.equals("1")) {
            System.out.print("Vers compte N°: ");
            int dstIdx = Integer.parseInt(scanner.nextLine()) - 1;
            dst = clientConnecte.getComptes().get(dstIdx);
        } else {
            System.out.print("Nom Bénéficiaire: "); // Simplification pour demo
            String nom = scanner.nextLine(); // En réalité on listerait les bénéficiaires
             // Ici on suppose qu'on a sélectionné un bénéficiaire et récupéré son RIB
             // Pour l'exemple complet, voir le code précédent des bénéficiaires
             System.out.println("⚠️ Simulation Virement Externe (nécessite RIB valide en DB localement pour tester).");
             return; 
        }

        if(dst != null) {
            System.out.print("Montant: ");
            double m = Double.parseDouble(scanner.nextLine());
            try { banqueService.effectuerVirement(src, dst, m); } catch(Exception e) { System.out.println(e.getMessage()); }
        }
    }

    // --- PARTIE SIMULATION ---
    private static void flowSimulationAgence() {
        if (clientConnecte == null) {
            System.out.println("🔄 Connexion Auto Admin...");
            clientConnecte = clientDAO.seConnecter("test@test.com", "admin123"); 
            if(clientConnecte==null) { System.out.println("❌ Erreur Admin."); return; }
        }

        AgenceSimulation agence = new AgenceSimulation(); 
        agence.demarrerSimulation();

        boolean simActive = true;
        while (simActive) {
            System.out.println("\n▓▓▓▓▓ COMMANDES DIRECTEUR ▓▓▓▓▓");
            System.out.println(" [1] ➕ Recruter Guichetier");
            System.out.println(" [2] ➖ Licencier (Virer le dernier)");
            System.out.println(" [3] ⚠️ Simuler Panne / Réparer");
            System.out.println(" [4] 📊 Voir Statistiques");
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

    // --- PARTIE ATM ---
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
                    case "1": processRetraitATM(compteCible, 200); break;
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
                        System.out.println("👋 Merci et à bientôt.");
                        atm = false;
                        break;
                    default: System.out.println("Option indisponible.");
                }
            }
        } else {
            System.out.println("❌ Carte invalide ou PIN incorrect. Carte avalée !");
        }
    }

    // Helpers
    private static Compte authentifierCarte(String num, String pin) {
        try {
            Connection con = DbConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT compte_id FROM cartes WHERE numero_carte='"+num+"' AND code_pin='"+pin+"'").executeQuery();
            if(rs.next()) return compteDAO.getCompteById(rs.getInt("compte_id"));
        } catch(Exception e) {}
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
                System.out.println(" Montant: " + montant + " DH");
                System.out.println(" Restant: " + c.getSolde() + " DH");
                System.out.println("--------------------------------------");
            }
        } catch (Exception e) {
            System.out.println("❌ Transaction Refusée : " + e.getMessage());
        }
    }
}