import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BankingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String accountFileName = "accounts.txt";
        HashMap<Integer, Account> accounts = Account.loadAccounts(accountFileName);

        while (true) {
            System.out.println("\n============= Welcome to the SAB Bank ===============");
            System.out.println("1. Access Account");
            System.out.println("2. Create New Account");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int operation = sc.nextInt();

            switch (operation) {
                case 1 -> accessAccount(sc, accounts, accountFileName);
                case 2 -> createAccount(sc, accounts, accountFileName);
                case 3 -> {
                    System.out.println("\nThank you! Visit again..");
                    sc.close();
                    return;
                }
                default -> System.out.println("\nPlease enter the correct choice!");
            }
        }
    }

    public static void accessAccount(Scanner sc, HashMap<Integer, Account> accounts, String accountFileName) {
        System.out.print("Enter your Account Number: ");
        int accId = sc.nextInt();
        if (!accounts.containsKey(accId)) {
            System.out.println("Account not found!");
            return;
        }

        Account acc = accounts.get(accId);
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String dt = now.format(format);

        System.out.println("\n====== Welcome to SAB Bank " + acc.getAccountHolder() + " =====");
        final int attemptPerDay = 3;
        int attempt = 0;
        System.out.println("Enter the Pincode");
        while (attempt < attemptPerDay) {
            
            String pinInput = pinRead();
            
            if (acc.checkPassword(pinInput)) {
                String login = "Login [ " + dt + " ]";
                acc.transactionsUpdate(login);

                while (true) {
                    System.out.println("\n===== ATM MENU =====");
                    System.out.println("1. Deposit");
                    System.out.println("2. Withdrawal");
                    System.out.println("3. Balance");
                    System.out.println("4. Mini Statement");
                    System.out.println("5. Display All Transactions");
                    System.out.println("6. Account Details");
                    System.out.println("7. Exit");
                    System.out.print("\nEnter your choice: ");

                    int option = sc.nextInt();
                    switch (option) {
                        case 1 -> {
                            System.out.print("\nEnter the amount to Deposit: ");
                            int depositAmount = sc.nextInt();
                            acc.deposit(depositAmount);
                            saveAccounts(accountFileName, accounts);
                        }
                        case 2 -> {
                            System.out.print("\nEnter the amount to Withdrawal: ");
                            int withdrawalAmount = sc.nextInt();
                            acc.withdrawal(withdrawalAmount);
                            saveAccounts(accountFileName, accounts);
                        }
                        case 3 -> acc.balance();
                        case 4 -> acc.miniStatement();
                        case 5 -> acc.displayAllTransactions();
                        case 6 -> acc.accountDetails();
                        case 7 -> {
                            System.out.println("\nThank you! Logging out..");
                            return; 
                        }
                        default -> System.out.println("\nPlease enter the correct choice!");
                    }
                    System.out.println("\n=========================================");
                }
            }
            attempt+=1;
            if (attempt == attemptPerDay) {
                System.out.println("Sorry, you have exceeded your chances for today. Try again tomorrow.");
                return;
            }
             else {
                System.out.println("Please enter the Correct Password!!");
                System.out.println("\nAttempt Remaining: " + (attemptPerDay - attempt));
            }
        }
    }

    public static void createAccount(Scanner sc, HashMap<Integer, Account> accounts, String accountFileName) {
        System.out.print("Enter the AccountID: ");
        int id = sc.nextInt();
        if (accounts.containsKey(id)) {
            System.out.println("Account already exists!!");
            return;
        }
        sc.nextLine(); 

        System.out.print("Enter the UserName: ");
        String name = sc.nextLine();

        System.out.print("Enter the Password (PIN): ");
        String password = pinRead();

        System.out.print("Enter the initial Deposit: ");
        int initialDeposit = sc.nextInt();
        if (initialDeposit < 0) {
            System.out.println("Initial deposit must be positive!");
            return;
        }

        Account newAccount = new Account(id, name, password, initialDeposit);
        accounts.put(id, newAccount);
        saveAccounts(accountFileName, accounts);
        System.out.println("Account created successfully for " + name);
        newAccount.accountDetails();
    }

    public static void saveAccounts(String fileName, HashMap<Integer, Account> accounts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
            for (Account acc : accounts.values()) {
                writer.write(acc.getAccountID() + "," + acc.getAccountHolder() + "," + acc.getPassword() + "," + acc.getBalance());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    public static String pinRead() {
        StringBuilder pin = new StringBuilder();
        try {
            while (true) {
                int input = System.in.read();
                if (input == 10 || input == 13) {
                    System.out.println();
                    break;
                } else if (input == 8 || input == 127) {
                    if (pin.length() > 0) {
                        pin.deleteCharAt(pin.length() - 1);
                        System.out.print("\b \b");
                        System.out.flush();
                    }
                } else if (Character.isDigit(input)) {
                    pin.append((char) input);
                    System.out.print("*");
                    System.out.flush();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return pin.toString();
    }
}

class Account {
    private int accountId;
    private String accountHolder;
    private int balance;
    private String password; 
    private ArrayList<String> transactions;
    private String transactionFile;

    public Account(int accountId, String accountHolder, String password, int balance) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.password = password;
        this.balance = balance;
        this.transactions = new ArrayList<>();
        this.transactionFile = "transactions_" + accountId + ".txt";
        loadTransactions();
    }

    public int getAccountID() { return accountId; }
    public String getPassword() { return password; }
    public String getAccountHolder() { return accountHolder; }
    public int getBalance() { return balance; }

    private String DateAndTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return now.format(format);
    }

    public boolean checkPassword(String inputPin) {
        return password.equals(inputPin); 
    }

    public void deposit(int amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount!");
            return;
        }
        balance += amount;
        String record = "[ " + DateAndTime() + " ] Deposited: " + amount + ", New Balance: " + balance;
        transactions.add(record); 
        transactionsUpdate(record);
        System.out.println("Successfully Deposited!! Current Balance: " + balance);
    }

    public void withdrawal(int amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return;
        }
        if (balance < amount) {
            System.out.println("Insufficient Balance!! Current Balance: " + balance);
            return;
        }
        balance -= amount;
        String record = "[ " + DateAndTime() + " ] Withdrawal: " + amount + ", New Balance: " + balance;
        transactions.add(record); 
        transactionsUpdate(record);
        System.out.println("Successfully Withdrawal!! Current Balance: " + balance);
    }

    public void balance() {
        System.out.println("Balance: " + balance);
    }

    public void miniStatement() {
        System.out.println("\n====== Mini Statement ======");
        int start = Math.max(0, transactions.size() - 5);
        for (int i = start; i < transactions.size(); i++) {
            System.out.println(transactions.get(i));
        }
    }

    public void displayAllTransactions() {
        System.out.println("\n====== Transactions ======");
        for (String tx : transactions) {
            System.out.println(tx);
        }
        System.out.println("Total Transactions: " + transactions.size());
    }

    public void accountDetails() {
        System.out.println("\n====== Account Details ======");
        System.out.printf("Account Holder ID   : %d\n", accountId);
        System.out.printf("Account Holder Name : %s\n", accountHolder);
        System.out.printf("Balance             : %d\n", balance);
    }

    public void transactionsUpdate(String record) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionFile, true))) {
            writer.write(record);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
        if (record.contains("Deposited") || record.contains("Withdrawal")) {
           transactions.add(record);
        }
    }

    public void loadTransactions() {
        try {
            File file = new File(transactionFile);
            if (!file.exists()) file.createNewFile();
            transactions.clear();
            try (BufferedReader reader = new BufferedReader(new FileReader(transactionFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    transactions.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    public static HashMap<Integer, Account> loadAccounts(String fileName) {
        HashMap<Integer, Account> map = new HashMap<>();
        try {
            File file = new File(fileName);
            if (!file.exists()) file.createNewFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] arr = line.split(",");
                    int id = Integer.parseInt(arr[0].trim());
                    String name = arr[1].trim();
                    String password = arr[2].trim();
                    int balance = Integer.parseInt(arr[3].trim());
                    map.put(id, new Account(id, name, password, balance));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
        return map;
    }
}
