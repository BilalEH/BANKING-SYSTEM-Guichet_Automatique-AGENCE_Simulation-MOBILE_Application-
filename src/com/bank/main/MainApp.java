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
    
    // --- Outils Globaux ---
    private static Scanner scanner = new Scanner(System.in);
    private static ClientDAO clientDAO = new ClientDAO();
    private static CompteDAO compteDAO = new CompteDAO();
    private static BanqueService banqueService = new BanqueService();
    private static OperationDAO operationDAO = new OperationDAO();
    private static BeneficiaireDAO beneficiaireDAO = new BeneficiaireDAO();
    
    // --- Session Active ---
    private static Client clientConnecte = null;

    public static void main(String[] args) {
        // Force l'affichage UTF-8 pour les accents et émojis
        try { System.setOut(new PrintStream(System.out, true, "UTF-8")); } catch (Exception e) {}

        while (true) {
            afficherMenuGlobal();
        }
    }

    // ==========================================
    //      MENU PRINCIPAL (ROUTER)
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
            case "4": 
                System.out.println("Arrêt du système.");
                System.exit(0); 
                break;
            default: System.out.println("❌ Choix invalide.");
        }
    }

    // ==========================================
    //      PARTIE 1 : MOBILE APP (COMPLETE)
    // ==========================================
    private static void flowApplicationMobile() {
        System.out.println("\n📱 --- MOBILE APP LOGIN ---");
        System.out.print("📧 Email : "); String email = scanner.nextLine();
        System.out.print("🔑 Mot de passe : "); String pass = scanner.nextLine();
        
        clientConnecte = clientDAO.seConnecter(email, pass);
        
        if(clientConnecte == null) { System.out.println("❌ Login Incorrect."); return; }
        
        boolean session = true;
        while(session) {
            // Mise à jour des données
            clientConnecte.setComptes(compteDAO.getComptesByClient(clientConnecte));
            
            // On calcule le solde total de tous les comptes en une seule ligne fonctionnelle
            double soldeTotal = clientConnecte.getComptes().stream().mapToDouble(Compte::getSolde).sum();
            
            // Affichage Header
            System.out.println("\n-------------------------------------------");
            System.out.println("👤 ESPACE CLIENT : " + clientConnecte.getPrenom() + " " + clientConnecte.getNom());
            System.out.println("💰 PATRIMOINE TOTAL : " + soldeTotal + " DH");
            System.out.println("-------------------------------------------");
            
            System.out.println("1. 💰 Mes Comptes & Solde");
            System.out.println("2. 📜 Historique des Opérations");
            System.out.println("3. 👥 Gestion des Bénéficiaires");
            System.out.println("4. 🔄 Effectuer un Virement");
            System.out.println("5. ⚙️ Paramètres (Changer Mot de Passe)");
            System.out.println("6. 🧮 Simulation de Crédit");
            System.out.println("0. 🚪 Se Déconnecter");
            System.out.println("-------------------------------------------");
            System.out.print("> Votre choix : ");
            
            String ch = scanner.nextLine();
            
            switch(ch) {
                case "1": 
                     clientConnecte.getComptes().forEach(System.out::println);
                     break;
                case "2": 
                     if(!clientConnecte.getComptes().isEmpty()) operationDAO.afficherHistorique(clientConnecte.getComptes().get(0).getId());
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
                     System.out.print("New Pass:");
                     clientDAO.updatePassword(clientConnecte, scanner.nextLine());
                     break;
                case "6": simulerCredit(); break;
                case "0": session=false; clientConnecte=null; break;
            }
        }
    }

    // ==========================================
    //      PARTIE 2 : SIMULATION AGENCE
    // ==========================================
    private static void flowSimulationAgence() {
        // Auto-connexion Admin si nécessaire
        if (clientConnecte == null) {
            System.out.println("🔄 Connexion Auto Admin...");
            clientConnecte = clientDAO.seConnecter("test@test.com", "admin123"); 
            if(clientConnecte == null) { System.out.println("❌ Erreur Admin: Vérifiez la BDD."); return; }
        }

        System.out.println("\n--- 🏢 AGENCE VIRTUELLE ---");
        System.out.println("NOTE: Les logs s'affichent avec décalage (Tabs).");
        
        // FIX: Utilisation du constructeur sans argument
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

    // ==========================================
    //      PARTIE 3 : ATM (REALISTE)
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

    // ==========================================
    //      HELPERS (METHODES UTILITAIRES)
    // ==========================================

    // La méthode qui manquait dans ton code !
    private static void menuVirement() {
        System.out.println("\n--- 💸 VIREMENT BANCAIRE ---");
        System.out.println("1. Virement Interne (Vers mes comptes)");
        System.out.println("2. Virement Externe (Vers un bénéficiaire)");
        System.out.print("> Choix : ");
        String typeVirement = scanner.nextLine();

        // Check if client has accounts
        if (clientConnecte.getComptes().isEmpty()) {
            System.out.println("❌ Vous n'avez aucun compte pour envoyer de l'argent.");
            return;
        }

        // 1. Choix du Compte Source (De quel compte ?)
        System.out.println("\n--- 📤 COMPTE À DÉBITER ---");
        int i = 1;
        for(Compte c : clientConnecte.getComptes()) {
            System.out.println(i++ + ". " + c.toString());
        }
        System.out.print("Choisir le numéro : ");
        int srcIdx = -1;
        try {
            srcIdx = Integer.parseInt(scanner.nextLine()) - 1;
        } catch(Exception e) { System.out.println("❌ Erreur saisie."); return; }

        if (srcIdx < 0 || srcIdx >= clientConnecte.getComptes().size()) {
            System.out.println("❌ Compte invalide.");
            return;
        }
        Compte compteSource = clientConnecte.getComptes().get(srcIdx);

        // 2. Logique selon le type de virement
        Compte compteDest = null;

        if (typeVirement.equals("1")) {
            // --- VIREMENT INTERNE ---
            System.out.println("\n--- 📥 COMPTE À CRÉDITER (MES COMPTES) ---");
             i = 1;
            for(Compte c : clientConnecte.getComptes()) {
                System.out.println(i++ + ". " + c.toString());
            }
            System.out.print("Choisir le numéro : ");
            try {
                int dstIdx = Integer.parseInt(scanner.nextLine()) - 1;
                if (dstIdx == srcIdx) {
                    System.out.println("❌ Impossible de virer vers le même compte.");
                    return;
                }
                if (dstIdx >= 0 && dstIdx < clientConnecte.getComptes().size()) {
                    compteDest = clientConnecte.getComptes().get(dstIdx);
                }
            } catch(Exception e) {}

        } else if (typeVirement.equals("2")) {
            // --- VIREMENT BENEFICIAIRE ---
            System.out.println("\n--- 👥 CHOISIR UN BÉNÉFICIAIRE ---");
            java.util.List<Beneficiaire> list = beneficiaireDAO.getBeneficiairesByClient(clientConnecte.getId());
            
            if (list.isEmpty()) {
                System.out.println("❌ Aucun bénéficiaire enregistré. Ajoutez-en un d'abord (Option 3).");
                return;
            }
            
            int j = 1;
            for(Beneficiaire b : list) {
                System.out.println(j++ + ". " + b.getNom() + " (RIB: " + b.getRib() + ")");
            }
            System.out.print("Choisir le numéro : ");
            
            try {
                int benIdx = Integer.parseInt(scanner.nextLine()) - 1;
                if(benIdx >= 0 && benIdx < list.size()) {
                    String ribCible = list.get(benIdx).getRib();
                    // Ici on cherche le compte dans NOTRE base de données
                    compteDest = compteDAO.getCompteByRib(ribCible);
                    
                    if (compteDest == null) {
                        System.out.println("⚠️ Ce RIB n'existe pas dans notre banque (Simulation: Virement Externe).");
                        System.out.println("   L'argent sera débité mais pas crédité ailleurs (Hors Réseau).");
                        // Pour la simulation, on pourrait juste faire un retrait, 
                        // mais pour l'instant on bloque si le compte n'est pas trouvé pour rester cohérent.
                        // Ou bien on continue avec compteDest = null pour faire juste un retrait ?
                        // Restons simples : On bloque pour montrer qu'on vérifie le RIB.
                        return; 
                    }
                }
            } catch(Exception e) { System.out.println("❌ Erreur saisie."); return; }
        }

        // 3. Exécution du Virement
        if (compteSource != null && compteDest != null) {
            System.out.print("💸 Montant du virement (DH) : ");
            try {
                double montant = Double.parseDouble(scanner.nextLine());
                try {
					banqueService.effectuerVirement(compteSource, compteDest, montant);
				} catch (Exception e) {
					e.printStackTrace();
				}
                
                // Refresh des données locales
                clientConnecte.setComptes(compteDAO.getComptesByClient(clientConnecte));
            } catch(NumberFormatException e) {
                System.out.println("❌ Montant invalide.");
            }
        } else {
            System.out.println("❌ Opération annulée (Compte destination introuvable).");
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
                System.out.println(" Montant: " + montant + " DH");
                System.out.println(" Restant: " + c.getSolde() + " DH");
                System.out.println("--------------------------------------");
            }
        } catch (Exception e) {
            System.out.println("❌ Transaction Refusée : " + e.getMessage());
        }
    }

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