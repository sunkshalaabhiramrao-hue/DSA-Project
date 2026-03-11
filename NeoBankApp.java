package DSA2;

import java.util.Scanner;

public class NeoBankApp {
    private static BankService bank = new BankService();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // ensure any in-memory data is persisted when JVM shuts down
        Runtime.getRuntime().addShutdownHook(new Thread(() -> bank.persist()));

        while (true) {
            System.out.println("\n===  NEO BANK MAIN MENU ===");
            System.out.println("1. Register\n2. Login\n3. Exit");
            int choice = sc.nextInt();

            if (choice == 1) {
                System.out.print("Name: "); sc.nextLine(); String name = sc.nextLine();
                System.out.print("Username: "); String u = sc.next();
                System.out.print("Password: "); String p = sc.next();
                System.out.print("Deposit: "); double d = sc.nextDouble();
                
                String id = bank.registerAccount(u, p, name, d);
                System.out.println("ACCOUNT CREATED! YOUR ID IS: " + id);
            } 
            else if (choice == 2) {
                System.out.print("Account ID: "); String id = sc.next();
                System.out.print("Password: "); String p = sc.next();
                Account user = bank.login(id, p);
                if (user != null) {
                    System.out.println("LOGIN SUCCESSFUL");
                    dashboard(user);
                } else System.out.println("Login Failed.");
            } 
            else break;
        }
    }

    private static void dashboard(Account acc) {
        while (true) {
            System.out.println("\n---  Welcome " + acc.fullName + " ---");
            // option 5 is labelled "Total Bank Funds" in the UI but will only
            // show the balance of the currently logged in account per requirements
            System.out.println("1. Profile\n2. Transfer Money\n3. Transaction History\n4. Login History\n5. Total Bank Funds\n6. Logout");
            int c = sc.nextInt();

            if (c == 1) {
                System.out.println("ID: " + acc.accountNo + " | Name: " + acc.fullName + " | Bal: " + acc.balance);
            } else if (c == 2) {
                System.out.print("Enter Recipient Account ID: ");
                String recId = sc.next();
                System.out.print("Enter Amount: ");
                double amt = sc.nextDouble();
                
                // Call the fixed transfer logic
                String result = bank.transferFunds(acc, recId, amt);
                System.out.println(result);
            } else if (c == 3) {
                acc.transactionHistory.forEach(System.out::println);
            } else if (c == 4) {
                for(int i = acc.loginHistory.size()-1; i>=0; i--) System.out.println(acc.loginHistory.get(i));
            } else if (c == 5) {
                // user selected the "Total Bank Funds" option; show only this
                // account's balance rather than summing across all accounts
                System.out.println("Your account balance: " + acc.balance);
            } else break;
        }
    }
}