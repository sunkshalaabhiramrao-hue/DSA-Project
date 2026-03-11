package DSA2;

import java.util.*;

import java.io.*;

public class BankService {
    // DSA: HashMap for O(1) account lookups
    private Map<String, Account> accountMap = new HashMap<>();
    private Random random = new Random();

    // file used for persistence
    private static final String DATA_FILE = "bankdata.ser";

    public BankService() {
        loadData();
    }

    // Auto-generate unique 10-digit ID
    public String registerAccount(String user, String pass, String name, double initial) {
        String autoId;
        do {
            autoId = String.valueOf((long)(random.nextDouble() * 9000000000L) + 1000000000L);
        } while (accountMap.containsKey(autoId));
        
        Account newAcc = new Account(autoId, user, pass, name, initial);
        accountMap.put(autoId, newAcc);
        saveData(); // persist after modification
        return autoId;
    }

    public Account login(String accNo, String pass) {
        Account acc = accountMap.get(accNo);
        if (acc != null && acc.password.equals(pass)) {
            acc.loginHistory.push("Logged in: " + new Date());
            saveData(); // record login event
            return acc;
        }
        return null;
    }

    // FIXED TRANSFER LOGIC
    public String transferFunds(Account sender, String receiverId, double amount) {
        // 1. Check if recipient exists in HashMap
        Account receiver = accountMap.get(receiverId);
        
        if (receiver == null) {
            return "FAILED: Receiver Account ID " + receiverId + " not found.";
        }
        
        // 2. Prevent self-transfer
        if (sender.accountNo.equals(receiverId)) {
            return "FAILED: Cannot transfer money to yourself.";
        }

        // 3. Check balance
        if (sender.balance < amount) {
            return "FAILED: Insufficient funds. Your balance is " + sender.balance;
        }

        // 4. Execute Transaction
        sender.balance -= amount;
        receiver.balance += amount;

        // 5. Update Histories (LinkedList addFirst for O(1))
        String time = new Date().toString();
        sender.transactionHistory.addFirst("[" + time + "] SENT " + amount + " TO " + receiverId);
        receiver.transactionHistory.addFirst("[" + time + "] RCVD " + amount + " FROM " + sender.accountNo);

        saveData(); // persist after successful transfer
        return "SUCCESS: " + amount + " transferred to " + receiver.fullName;
    }

    /**
     * Return the sum of all account balances currently stored.
     */
    public double getTotalFunds() {
        double total = 0;
        for (Account a : accountMap.values()) {
            total += a.balance;
        }
        return total;
    }

    /**
     * Serialize the account map to disk so data survives program exit.
     */
    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(accountMap);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    /**
     * Public wrapper to allow callers to flush data (e.g. shutdown hook).
     */
    public void persist() {
        saveData();
    }

    /**
     * Load persisted accounts if the data file exists.
     */
    @SuppressWarnings("unchecked")
    private void loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            return; // nothing to load yet
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = in.readObject();
            if (obj instanceof Map) {
                accountMap = (Map<String, Account>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load data: " + e.getMessage());
        }
    }
}