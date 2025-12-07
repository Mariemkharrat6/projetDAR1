package java.com.bnpl.server;



import java.com.bnpl.server.service.LoanServiceImpl;
import java.com.bnpl.server.service.UserServiceImpl;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class BNPLServer {
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du serveur BNPL RMI...");

            // Créer le registre RMI sur le port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            System.out.println("✅ Registre RMI créé sur le port 1099");

            // Créer les instances des services
            UserServiceImpl userService = new UserServiceImpl();
            LoanServiceImpl loanService = new LoanServiceImpl();

            // Enregistrer les services dans le registre
            registry.rebind("UserService", userService);
            registry.rebind("LoanService", loanService);

            System.out.println("✅ Services enregistrés dans le registre RMI:");
            System.out.println("   👤 UserService");
            System.out.println("   💰 LoanService");
            System.out.println("\n🎉 Serveur BNPL prêt à recevoir des connexions!");
            System.out.println("📡 Adresse: rmi://localhost:1099/");

            // Garder le serveur en fonctionnement
            System.out.println("\n🔄 Serveur en cours d'exécution...");
            System.out.println("Appuyez sur Ctrl+C pour arrêter");

        } catch (Exception e) {
            System.err.println("❌ Erreur du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
