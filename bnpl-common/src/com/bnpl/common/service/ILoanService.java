package java.com.bnpl.common.service;

import java.com.bnpl.common.model.Loan;
import java.com.bnpl.common.model.Transaction;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ILoanService extends Remote {
    Loan requestLoan(String userId, double amount, int installments) throws RemoteException;
    boolean approveLoan(String loanId) throws RemoteException;
    boolean rejectLoan(String loanId) throws RemoteException;
    Transaction makePayment(String loanId, double amount) throws RemoteException;
    List<Loan> getUserLoans(String userId) throws RemoteException;
    List<Loan> getAllPendingLoans() throws RemoteException;
    Loan getLoanById(String loanId) throws RemoteException;
}
