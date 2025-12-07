package java.com.bnpl.server.service;

import java.com.bnpl.common.model.User;
import java.com.bnpl.common.service.IUserService;
import java.com.bnpl.server.dao.InMemoryDatabase;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.UUID;

public class UserServiceImpl extends UnicastRemoteObject implements IUserService {

    private final InMemoryDatabase database;

    public UserServiceImpl() throws RemoteException {
        super();
        this.database = InMemoryDatabase.getInstance();
    }

    @Override
    public User registerUser(String username, String password, String email) throws RemoteException {
        System.out.println("📝 Tentative d'inscription pour: " + username);

        // Vérifier si l'utilisateur existe déjà
        User existingUser = database.findUserByUsername(username);
        if (existingUser != null) {
            throw new RemoteException("L'utilisateur existe déjà");
        }

        // Créer un nouvel utilisateur
        String userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
        User newUser = new User(userId, username, password, email);

        // Sauvegarder dans la base de données
        database.saveUser(newUser);

        System.out.println("✅ Utilisateur inscrit: " + username + " (ID: " + userId + ")");
        return newUser;
    }

    @Override
    public User loginUser(String username, String password) throws RemoteException {
        System.out.println("🔑 Tentative de connexion pour: " + username);

        User user = database.findUserByUsername(username);
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }

        if (!user.getPassword().equals(password)) {
            throw new RemoteException("Mot de passe incorrect");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RemoteException("Compte non actif");
        }

        System.out.println("✅ Connexion réussie: " + username);
        return user;
    }

    @Override
    public User getUserById(String userId) throws RemoteException {
        User user = database.findUserById(userId);
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }
        return user;
    }

    @Override
    public boolean updateUserCredit(String userId, double newCreditLimit) throws RemoteException {
        User user = database.findUserById(userId);
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }

        user.setCreditLimit(new BigDecimal(newCreditLimit));
        database.saveUser(user);

        System.out.println("💰 Crédit mis à jour pour " + user.getUsername() + ": " + newCreditLimit);
        return true;
    }

    @Override
    public boolean checkCreditAvailability(String userId, double amount) throws RemoteException {
        User user = database.findUserById(userId);
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }

        BigDecimal requestedAmount = new BigDecimal(amount);
        BigDecimal availableCredit = user.getCreditLimit().subtract(user.getCurrentDebt());

        boolean available = availableCredit.compareTo(requestedAmount) >= 0;

        System.out.println("💳 Vérification crédit pour " + user.getUsername() +
                ": Montant=" + amount +
                ", Disponible=" + availableCredit +
                ", Autorisé=" + available);

        return available;
    }
}