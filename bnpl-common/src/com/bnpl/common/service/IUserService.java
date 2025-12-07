package java.com.bnpl.common.service;

import java.com.bnpl.common.model.User;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService extends Remote {
    User registerUser(String username, String password, String email) throws RemoteException;
    User loginUser(String username, String password) throws RemoteException;
    User getUserById(String userId) throws RemoteException;
    boolean updateUserCredit(String userId, double newCreditLimit) throws RemoteException;
    boolean checkCreditAvailability(String userId, double amount) throws RemoteException;
}
