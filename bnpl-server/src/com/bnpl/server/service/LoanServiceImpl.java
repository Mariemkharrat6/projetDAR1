package java.com.bnpl.server.service;

import java.com.bnpl.common.model.User;
import java.com.bnpl.common.service.ILoanService;
import java.com.bnpl.server.dao.InMemoryDatabase;

import java.com.bnpl.common.model.Loan;
import java.com.bnpl.common.model.Transaction;



import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class LoanServiceImpl extends UnicastRemoteObject implements ILoanService {

    private final InMemoryDatabase database;

    public LoanServiceImpl() throws RemoteException {
        super();
        this.database = InMemoryDatabase.getInstance();
    }

    @Override
    public Loan requestLoan(String userId, double amount, int installments) throws RemoteException {
        System.out.println("📋 Nouvelle demande de prêt: User=" + userId +
                ", Montant=" + amount +
                ", Échéances=" + installments);

        // Vérifier l'utilisateur
        User user = database.findUserById(userId);
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }

        // Vérifier le statut de l'utilisateur
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RemoteException("Compte utilisateur non actif");
        }

        // Vérifier la disponibilité du crédit
        BigDecimal requestedAmount = new BigDecimal(amount);
        BigDecimal availableCredit = user.getCreditLimit().subtract(user.getCurrentDebt());

        if (availableCredit.compareTo(requestedAmount) < 0) {
            throw new RemoteException("Crédit insuffisant. Disponible: " + availableCredit);
        }

        // Créer le prêt
        String loanId = "loan_" + UUID.randomUUID().toString().substring(0, 8);
        Loan loan = new Loan(loanId, userId, requestedAmount, installments);

        // Calculer la date d'échéance (1 mois à partir de maintenant)
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1);
        loan.setDueDate(calendar.getTime());

        // Sauvegarder le prêt
        database.saveLoan(loan);

        System.out.println("✅ Demande de prêt créée: " + loanId + " pour " + user.getUsername());
        return loan;
    }

    @Override
    public boolean approveLoan(String loanId) throws RemoteException {
        System.out.println("✅ Tentative d'approbation du prêt: " + loanId);

        Loan loan = database.findLoanById(loanId);
        if (loan == null) {
            throw new RemoteException("Prêt non trouvé");
        }

        if (!"PENDING".equals(loan.getStatus())) {
            throw new RemoteException("Le prêt n'est pas en attente d'approbation");
        }

        User user = database.findUserById(loan.getUserId());
        if (user == null) {
            throw new RemoteException("Utilisateur non trouvé");
        }

        // Mettre à jour le statut du prêt
        loan.setStatus("APPROVED");

        // Mettre à jour la dette de l'utilisateur
        BigDecimal newDebt = user.getCurrentDebt().add(loan.getAmount());
        user.setCurrentDebt(newDebt);
        database.saveUser(user);

        // Créer une transaction pour le décaissement
        Transaction disbursement = new Transaction(
                "tx_" + UUID.randomUUID().toString().substring(0, 8),
                loanId,
                user.getId(),
                loan.getAmount(),
                "LOAN_DISBURSEMENT"
        );
        database.saveTransaction(disbursement);

        System.out.println("✅ Prêt approuvé: " + loanId + " pour " + user.getUsername());
        return true;
    }

    @Override
    public boolean rejectLoan(String loanId) throws RemoteException {
        Loan loan = database.findLoanById(loanId);
        if (loan == null) {
            throw new RemoteException("Prêt non trouvé");
        }

        loan.setStatus("REJECTED");
        System.out.println("❌ Prêt rejeté: " + loanId);
        return true;
    }

    @Override
    public Transaction makePayment(String loanId, double amount) throws RemoteException {
        System.out.println("💰 Tentative de paiement: Prêt=" + loanId + ", Montant=" + amount);

        Loan loan = database.findLoanById(loanId);
        if (loan == null) {
            throw new RemoteException("Prêt non trouvé");
        }

        if (!"APPROVED".equals(loan.getStatus())) {
            throw new RemoteException("Le prêt n'est pas actif");
        }

        BigDecimal paymentAmount = new BigDecimal(amount);
        BigDecimal remainingAmount = loan.getRemainingAmount();

        // Vérifier si le paiement est valide
        if (paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RemoteException("Montant de paiement invalide");
        }

        if (paymentAmount.compareTo(remainingAmount) > 0) {
            throw new RemoteException("Montant supérieur au solde restant: " + remainingAmount);
        }

        // Mettre à jour le solde du prêt
        BigDecimal newRemaining = remainingAmount.subtract(paymentAmount);
        loan.setRemainingAmount(newRemaining);

        // Si le prêt est entièrement payé
        if (newRemaining.compareTo(BigDecimal.ZERO) == 0) {
            loan.setStatus("PAID");

            // Mettre à jour la dette de l'utilisateur
            User user = database.findUserById(loan.getUserId());
            if (user != null) {
                BigDecimal newDebt = user.getCurrentDebt().subtract(loan.getAmount());
                user.setCurrentDebt(newDebt);
                database.saveUser(user);
            }
        }

        // Créer la transaction
        String transactionId = "tx_" + UUID.randomUUID().toString().substring(0, 8);
        Transaction payment = new Transaction(
                transactionId,
                loanId,
                loan.getUserId(),
                paymentAmount,
                "PAYMENT"
        );
        database.saveTransaction(payment);

        System.out.println("✅ Paiement effectué: " + amount + " sur prêt " + loanId);
        return payment;
    }

    @Override
    public List<Loan> getUserLoans(String userId) throws RemoteException {
        return database.findLoansByUserId(userId);
    }

    @Override
    public List<Loan> getAllPendingLoans() throws RemoteException {
        return database.getLoansByStatus("PENDING");
    }

    @Override
    public Loan getLoanById(String loanId) throws RemoteException {
        Loan loan = database.findLoanById(loanId);
        if (loan == null) {
            throw new RemoteException("Prêt non trouvé");
        }
        return loan;
    }
}