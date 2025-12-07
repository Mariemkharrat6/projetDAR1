package com.bnpl.server.client;



import com.bnpl.common.model.Loan;
import com.bnpl.common.model.Transaction;
import com.bnpl.common.model.User;
import com.bnpl.common.service.ILoanService;
import com.bnpl.common.service.IUserService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BNPLClient {
    private static IUserService userService;
    private static ILoanService loanService;
    private static User currentUser;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            System.out.println("🔌 Connexion au serveur BNPL...");

            // Se connecter au registre RMI
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            // Obtenir les références aux services
            userService = (IUserService) registry.lookup("UserService");
            loanService = (ILoanService) registry.lookup("LoanService");

            System.out.println("✅ Connecté au serveur BNPL!");

            // Menu principal
            boolean running = true;
            while (running) {
                if (currentUser == null) {
                    running = showMainMenu();
                } else {
                    running = showUserMenu();
                }
            }

            System.out.println("\n👋 Au revoir! Merci d'utiliser BNPL.");

        } catch (Exception e) {
            System.err.println("❌ Erreur client: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean showMainMenu() {
        System.out.println("\n=== BNPL - Buy Now Pay Later ===");
        System.out.println("1. S'inscrire");
        System.out.println("2. Se connecter");
        System.out.println("3. Quitter");
        System.out.print("Choisissez une option: ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // Consommer la nouvelle ligne

        switch (choice) {
            case 1:
                registerUser();
                break;
            case 2:
                loginUser();
                break;
            case 3:
                return false;
            default:
                System.out.println("❌ Option invalide");
        }
        return true;
    }

    private static void registerUser() {
        try {
            System.out.println("\n--- Inscription ---");
            System.out.print("Nom d'utilisateur: ");
            String username = scanner.nextLine();

            System.out.print("Mot de passe: ");
            String password = scanner.nextLine();

            System.out.print("Email: ");
            String email = scanner.nextLine();

            User newUser = userService.registerUser(username, password, email);
            System.out.println("✅ Inscription réussie!");
            System.out.println("Votre ID utilisateur: " + newUser.getId());
            System.out.println("Limite de crédit initiale: " + newUser.getCreditLimit());

        } catch (Exception e) {
            System.out.println("❌ Erreur d'inscription: " + e.getMessage());
        }
    }

    private static void loginUser() {
        try {
            System.out.println("\n--- Connexion ---");
            System.out.print("Nom d'utilisateur: ");
            String username = scanner.nextLine();

            System.out.print("Mot de passe: ");
            String password = scanner.nextLine();

            currentUser = userService.loginUser(username, password);
            System.out.println("✅ Connexion réussie!");
            System.out.println("Bienvenue, " + currentUser.getUsername() + "!");

        } catch (Exception e) {
            System.out.println("❌ Erreur de connexion: " + e.getMessage());
        }
    }

    private static boolean showUserMenu() {
        System.out.println("\n=== Menu Utilisateur ===");
        System.out.println("Bienvenue, " + currentUser.getUsername() + "!");
        System.out.println("Crédit disponible: " +
                currentUser.getCreditLimit().subtract(currentUser.getCurrentDebt()));
        System.out.println("\n1. Demander un prêt");
        System.out.println("2. Voir mes prêts");
        System.out.println("3. Effectuer un paiement");
        System.out.println("4. Vérifier mon crédit");
        System.out.println("5. Se déconnecter");
        System.out.print("Choisissez une option: ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // Consommer la nouvelle ligne

        switch (choice) {
            case 1:
                requestLoan();
                break;
            case 2:
                viewMyLoans();
                break;
            case 3:
                makePayment();
                break;
            case 4:
                checkCredit();
                break;
            case 5:
                currentUser = null;
                System.out.println("✅ Déconnexion réussie");
                break;
            default:
                System.out.println("❌ Option invalide");
        }
        return true;
    }

    private static void requestLoan() {
        try {
            System.out.println("\n--- Demande de Prêt ---");

            // Vérifier d'abord le crédit disponible
            System.out.println("Votre limite de crédit: " + currentUser.getCreditLimit());
            System.out.println("Votre dette actuelle: " + currentUser.getCurrentDebt());
            System.out.println("Crédit disponible: " +
                    currentUser.getCreditLimit().subtract(currentUser.getCurrentDebt()));

            System.out.print("Montant du prêt: ");
            double amount = scanner.nextDouble();

            System.out.print("Nombre d'échéances (1-12): ");
            int installments = scanner.nextInt();
            scanner.nextLine(); // Consommer la nouvelle ligne

            Loan newLoan = loanService.requestLoan(currentUser.getId(), amount, installments);
            System.out.println("✅ Demande de prêt soumise avec succès!");
            System.out.println("ID du prêt: " + newLoan.getLoanId());
            System.out.println("Montant: " + newLoan.getAmount());
            System.out.println("Échéances: " + newLoan.getInstallmentCount());
            System.out.println("Montant par échéance: " + newLoan.getInstallmentAmount());
            System.out.println("Statut: " + newLoan.getStatus());

            // Demander l'approbation immédiate (pour la démo)
            System.out.print("\nVoulez-vous approuver ce prêt maintenant? (oui/non): ");
            String approve = scanner.nextLine();
            if (approve.equalsIgnoreCase("oui")) {
                boolean approved = loanService.approveLoan(newLoan.getLoanId());
                if (approved) {
                    System.out.println("✅ Prêt approuvé et décaissé!");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Erreur lors de la demande de prêt: " + e.getMessage());
        }
    }

    private static void viewMyLoans() {
        try {
            System.out.println("\n--- Mes Prêts ---");
            List<Loan> loans = loanService.getUserLoans(currentUser.getId());

            if (loans.isEmpty()) {
                System.out.println("Aucun prêt trouvé.");
            } else {
                System.out.println("Nombre de prêts: " + loans.size());
                System.out.println("----------------------------------------");
                for (Loan loan : loans) {
                    System.out.println("ID: " + loan.getLoanId());
                    System.out.println("Montant: " + loan.getAmount());
                    System.out.println("Reste à payer: " + loan.getRemainingAmount());
                    System.out.println("Échéances: " + loan.getInstallmentCount());
                    System.out.println("Statut: " + loan.getStatus());
                    System.out.println("Date de création: " + loan.getStartDate());
                    System.out.println("----------------------------------------");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Erreur lors de la récupération des prêts: " + e.getMessage());
        }
    }

    private static void makePayment() {
        try {
            System.out.println("\n--- Effectuer un Paiement ---");

            // Afficher les prêts actifs
            List<Loan> loans = loanService.getUserLoans(currentUser.getId());
            List<Loan> activeLoans = new ArrayList<>();

            for (Loan loan : loans) {
                if ("APPROVED".equals(loan.getStatus())) {
                    activeLoans.add(loan);
                }
            }

            if (activeLoans.isEmpty()) {
                System.out.println("Aucun prêt actif trouvé.");
                return;
            }

            System.out.println("Prêts actifs:");
            for (int i = 0; i < activeLoans.size(); i++) {
                Loan loan = activeLoans.get(i);
                System.out.println((i + 1) + ". ID: " + loan.getLoanId() +
                        " | Montant: " + loan.getAmount() +
                        " | Reste: " + loan.getRemainingAmount());
            }

            System.out.print("\nChoisissez un prêt (numéro): ");
            int loanIndex = scanner.nextInt() - 1;
            scanner.nextLine();

            if (loanIndex < 0 || loanIndex >= activeLoans.size()) {
                System.out.println("❌ Choix invalide");
                return;
            }

            Loan selectedLoan = activeLoans.get(loanIndex);

            System.out.print("Montant du paiement (minimum " +
                    selectedLoan.getInstallmentAmount() + "): ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            Transaction payment = loanService.makePayment(selectedLoan.getLoanId(), amount);
            System.out.println("✅ Paiement effectué avec succès!");
            System.out.println("ID de transaction: " + payment.getTransactionId());
            System.out.println("Date: " + payment.getTransactionDate());
            System.out.println("Type: " + payment.getType());

            currentUser = userService.getUserById(currentUser.getId());

        } catch (Exception e) {
            System.out.println("❌ Erreur lors du paiement: " + e.getMessage());
        }
    }

    private static void checkCredit() {
        try {
            System.out.println("\n--- Informations de Crédit ---");
            System.out.println("Utilisateur: " + currentUser.getUsername());
            System.out.println("Limite de crédit: " + currentUser.getCreditLimit());
            System.out.println("Dette actuelle: " + currentUser.getCurrentDebt());
            System.out.println("Crédit disponible: " +
                    currentUser.getCreditLimit().subtract(currentUser.getCurrentDebt()));

            System.out.print("\nVoulez-vous vérifier la disponibilité pour un montant spécifique? (oui/non): ");
            String response = scanner.nextLine();

            if (response.equalsIgnoreCase("oui")) {
                System.out.print("Montant à vérifier: ");
                double amount = scanner.nextDouble();
                scanner.nextLine(); // Consommer la nouvelle ligne

                boolean available = userService.checkCreditAvailability(currentUser.getId(), amount);
                if (available) {
                    System.out.println("✅ Crédit disponible pour " + amount);
                } else {
                    System.out.println("❌ Crédit insuffisant pour " + amount);
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Erreur: " + e.getMessage());
        }
    }
}
