package DSA2;

import java.io.Serializable;
import java.util.*;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    String accountNo, username, password, fullName;
    double balance;
    LinkedList<String> transactionHistory;
    Stack<String> loginHistory;

    public Account(String accountNo, String username, String password, String fullName, double balance) {
        this.accountNo = accountNo;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.balance = balance;
        this.transactionHistory = new LinkedList<>();
        this.loginHistory = new Stack<>();
        this.transactionHistory.add("Initial Deposit: " + balance);
    }
}