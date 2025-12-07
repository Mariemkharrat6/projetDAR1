package java.com.bnpl.server.dao;

import java.com.bnpl.common.model.Loan;
import java.com.bnpl.common.model.Transaction;
import java.com.bnpl.common.model.User;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InMemoryDatabase {
    // Collections pour stocker les données
    private Map<String, User> users;
    private Map<String, Loan> loans;
    private Map<String, Transaction> transactions;
    private Map<String, List<String>> userLoans; // userId -> List<loanId>

    private static InMemoryDatabase instance;

    private InMemoryDatabase() {
        users = new HashMap<>();
        loans = new HashMap<>();
        transactions = new HashMap<>();
        userLoans = new HashMap<>();

        // Ajouter des données de test
        initializeTestData();
    }

    public static synchronized InMemoryDatabase getInstance() {
        if (instance == null) {
            instance = new InMemoryDatabase();
        }
        return instance;
    }

    private void initializeTestData() {
        // Créer un utilisateur admin
        User admin = new User("admin1", "admin", "admin123", "admin@bnpl.com");
        admin.setCreditLimit(new BigDecimal("5000.00"));
        users.put(admin.getId(), admin);

        // Créer des utilisateurs de test
        User user1 = new User("user1", "john", "pass123", "john@email.com");
        users.put(user1.getId(), user1);

        User user2 = new User("user2", "jane", "pass123", "jane@email.com");
        users.put(user2.getId(), user2);
    }

    // Méthodes pour User
    public User saveUser(User user) {
        if (user.getId() == null) {
            user.setId(UUID.randomUUID().toString());
        }
        users.put(user.getId(), user);
        return user;
    }

    public User findUserById(String id) {
        return users.get(id);
    }

    public User findUserByUsername(String username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // Méthodes pour Loan
    public Loan saveLoan(Loan loan) {
        if (loan.getLoanId() == null) {
            loan.setLoanId(UUID.randomUUID().toString());
        }
        loans.put(loan.getLoanId(), loan);

        // Associer le prêt à l'utilisateur
        userLoans.computeIfAbsent(loan.getUserId(), k -> new ArrayList<>())
                .add(loan.getLoanId());

        return loan;
    }

    public Loan findLoanById(String loanId) {
        return loans.get(loanId);
    }

    public List<Loan> findLoansByUserId(String userId) {
        List<String> loanIds = userLoans.get(userId);
        if (loanIds == null) return new ArrayList<>();

        List<Loan> userLoansList = new ArrayList<>();
        for (String loanId : loanIds) {
            Loan loan = loans.get(loanId);
            if (loan != null) {
                userLoansList.add(loan);
            }
        }
        return userLoansList;
    }

    public List<Loan> getAllLoans() {
        return new ArrayList<>(loans.values());
    }

    public List<Loan> getLoansByStatus(String status) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.values()) {
            if (loan.getStatus().equals(status)) {
                result.add(loan);
            }
        }
        return result;
    }

    // Méthodes pour Transaction
    public Transaction saveTransaction(Transaction transaction) {
        if (transaction.getTransactionId() == null) {
            transaction.setTransactionId(UUID.randomUUID().toString());
        }
        transactions.put(transaction.getTransactionId(), transaction);
        return transaction;
    }

    public List<Transaction> findTransactionsByUserId(String userId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : transactions.values()) {
            if (transaction.getUserId().equals(userId)) {
                result.add(transaction);
            }
        }
        return result;
    }

    public List<Transaction> findTransactionsByLoanId(String loanId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : transactions.values()) {
            if (transaction.getLoanId().equals(loanId)) {
                result.add(transaction);
            }
        }
        return result;
    }
}
