
import java.util.Scanner;

public class BankSystem {

    // ===================== Customer =====================
    static abstract class Customer {
        private String customerId;
        private String name;

        public Customer(String customerId, String name) {
            this.customerId = customerId;
            this.name = name;
        }

        public String getCustomerId() {
            return customerId;
        }

        public String getName() {
            return name;
        }

        public abstract String getCustomerInfo();

        public String toString() {
            return getCustomerInfo();
        }
    }

    // ===================== IndividualCustomer =====================
    static class IndividualCustomer extends Customer {
        private String nationalId;

        public IndividualCustomer(String customerId, String name, String nationalId) {
            super(customerId, name);
            this.nationalId = nationalId;
        }

        public String getNationalId() {
            return nationalId;
        }

        public String getCustomerInfo() {
            return "IndividualCustomer[ID=" + getCustomerId()
                    + ", Name=" + getName()
                    + ", NationalID=" + nationalId + "]";
        }

        public String toString() {
            return getCustomerInfo();
        }
    }

    // ===================== BusinessCustomer =====================
    static class BusinessCustomer extends IndividualCustomer {
        private String companyName;
        private String taxNumber;

        public BusinessCustomer(String customerId, String name, String nationalId, String companyName, String taxNumber) {
            super(customerId, name, nationalId);
            this.companyName = companyName;
            this.taxNumber = taxNumber;
        }

        public String getCompanyName() {
            return companyName;
        }

        public String getTaxNumber() {
            return taxNumber;
        }

        public String getCustomerInfo() {
            return "BusinessCustomer[ID=" + getCustomerId()
                    + ", Name=" + getName()
                    + ", NationalID=" + getNationalId()
                    + ", Company=" + companyName
                    + ", TaxNumber=" + taxNumber + "]";
        }

        public String toString() {
            return getCustomerInfo();
        }
    }

    // ===================== HybridCustomer =====================
    static class HybridCustomer extends IndividualCustomer {
        private String companyName;
        private String taxNumber;

        public HybridCustomer(String customerId, String name, String nationalId, String companyName, String taxNumber) {
            super(customerId, name, nationalId);
            this.companyName = companyName;
            this.taxNumber = taxNumber;
        }

        public String getCompanyName() {
            return companyName;
        }

        public String getTaxNumber() {
            return taxNumber;
        }

        public String getCustomerInfo() {
            return "HybridCustomer[ID=" + getCustomerId()
                    + ", Name=" + getName()
                    + ", NationalID=" + getNationalId()
                    + ", Company=" + companyName
                    + ", TaxNumber=" + taxNumber + "]";
        }

        public String toString() {
            return getCustomerInfo();
        }
    }

    // ===================== Account =====================
    static abstract class Account {
        private String accountId;
        private double balance;
        private Customer owner;
        private String passward;
        private boolean isActive;

        public Account(String accountId, double initialBalance, Customer owner, String passward, boolean isActive) {
            this.accountId = accountId;
            this.balance = initialBalance;
            this.owner = owner;
            this.passward = passward;
            this.isActive = isActive;
        }

        public String getAccountId() {
            return accountId;
        }
        public String get_passward() {
            return passward;
        }
        public Customer getOwner() {
            return owner;
        }
        public synchronized double getBalance() {
            return balance;
        }

        public synchronized boolean get_isactive() {
            return isActive;
        }

        public synchronized void set_balance(double balance) {
            this.balance = balance;
        }

        public synchronized void set_active(boolean active_state) {
            this.isActive = active_state;
        }

        public synchronized void deposit(double amount) {
            balance += amount;
        }

        public synchronized boolean withdraw(double amount) {
            if (canWithdraw(amount)) {
                balance -= amount;
                return true;
            }
            return false;
        }

        public synchronized boolean canWithdraw(double amount) {
            return amount > 0 && balance >= amount;
        }

                public String toString() {
                    return getClass().getSimpleName()
                            + "[ID=" + accountId
                            + ", Balance=" + balance
                            + ", Owner=" + owner.getName()
                            + ", CustomerType=" + owner.getClass().getSimpleName()
                            + ", Active=" + isActive + "]";
                }
            }

    // ===================== GeneralAccount =====================
    static class GeneralAccount extends Account {
        public GeneralAccount(String accountId, double initialBalance, Customer owner, String passward, boolean isActive) {
            super(accountId, initialBalance, owner, passward, isActive);
        }

        public synchronized  boolean canWithdraw(double amount) {
            return amount > 0 && getBalance() >= amount;
        }
    }

    // ===================== SavingAccount =====================
    static class SavingAccount extends GeneralAccount {
        private double minimumBalance;

        public SavingAccount(String accountId, double initialBalance, Customer owner, String passward, boolean isActive, double minimumBalance) {
            super(accountId, initialBalance, owner, passward, isActive);
            this.minimumBalance = minimumBalance;
        }

        public double getMinimumBalance() {
            return minimumBalance;
        }

        public synchronized boolean canWithdraw(double amount) {
            return amount > 0 && (getBalance() - amount) >= minimumBalance;
        }

        public String toString() {
            return super.toString() + ", MinimumBalance=" + minimumBalance;
        }
    }

    // ===================== DailyAccount =====================
    static class DailyAccount extends GeneralAccount {
        private double dailyLimit;
        private double withdrawnToday;

        public DailyAccount(String accountId, double initialBalance, Customer owner, String passward, boolean isActive, double dailyLimit) {
            super(accountId, initialBalance, owner, passward, isActive);
            this.dailyLimit = dailyLimit;
            this.withdrawnToday = 0;
        }

        public double getDailyLimit() {
            return dailyLimit;
        }

        public synchronized double getWithdrawnToday() {
            return withdrawnToday;
        }

        public synchronized boolean canWithdraw(double amount) {
            return amount > 0 && getBalance() >= amount && (withdrawnToday + amount) <= dailyLimit;
        }

        public synchronized boolean withdraw(double amount) {
            if (canWithdraw(amount)) {
                set_balance(getBalance() - amount);
                withdrawnToday += amount;
                return true;
            }
            return false;
        }

        public synchronized void resetDailyLimit() {
            withdrawnToday = 0;
        }

        public String toString() {
            return super.toString() + ", DailyLimit=" + dailyLimit + ", WithdrawnToday=" + withdrawnToday;
        }
    }

    // ===================== Transaction =====================
    static class Transaction {
        private String transactionId;
        private String type;
        private double amount;
        private Account sourceAccount;
        private Account targetAccount;
        private volatile String status;

        public Transaction(String transactionId, String type, double amount, Account sourceAccount, Account targetAccount) {
            this.transactionId = transactionId;
            this.type = type;
            this.amount = amount;
            this.sourceAccount = sourceAccount;
            this.targetAccount = targetAccount;
            this.status = "pending";
        }

        public String getTransactionId() {
            return transactionId;
        }

        public String getStatus() {
            return status;
        }

        public boolean validate() {
            if (amount <= 0) {
                return false;
            }

            if (type.equals("deposit")) {
                return targetAccount != null && targetAccount.get_isactive();
            }

            if (type.equals("withdraw")) {
                return sourceAccount != null && sourceAccount.get_isactive() && sourceAccount.canWithdraw(amount);
            }

            if (type.equals("transfer")) {
                return sourceAccount != null
                        && targetAccount != null
                        && sourceAccount.get_isactive()
                        && targetAccount.get_isactive()
                        && sourceAccount.canWithdraw(amount);
            }

            return false;
        }

        public boolean executeInsideLock() {
            if (!validate()) {
                status = "failed";
                return false;
            }

            double oldSourceBalance = 0;
            double oldTargetBalance = 0;

            if (sourceAccount != null) {
                oldSourceBalance = sourceAccount.getBalance();
            }

            if (targetAccount != null) {
                oldTargetBalance = targetAccount.getBalance();
            }

            try {
                if (type.equals("deposit")) {
                    targetAccount.deposit(amount);
                } else if (type.equals("withdraw")) {
                    if (!sourceAccount.withdraw(amount)) {
                        throw new RuntimeException("Withdraw was rejected.");
                    }
                } else if (type.equals("transfer")) {
                    if (!sourceAccount.withdraw(amount)) {
                        throw new RuntimeException("Transfer withdraw was rejected.");
                    }
                    targetAccount.deposit(amount);
                }

                status = "success";
                return true;
            } catch (Exception e) {
                if (sourceAccount != null) {
                    sourceAccount.set_balance(oldSourceBalance);
                }

                if (targetAccount != null) {
                    targetAccount.set_balance(oldTargetBalance);
                }

                rollback();
                return false;
            }
        }
        public boolean executeSafely() {
            Account firstAccount = sourceAccount;
            Account secondAccount = targetAccount;

            if (firstAccount != null && secondAccount != null) {
                Account lock1;
                Account lock2;

                if (firstAccount.getAccountId().compareTo(secondAccount.getAccountId()) < 0) {
                    lock1 = firstAccount;
                    lock2 = secondAccount;
                } else {
                    lock1 = secondAccount;
                    lock2 = firstAccount;
                }

                synchronized (lock1) {
                    synchronized (lock2) {
                        return executeInsideLock();
                    }
                }
            }

            Account onlyAccount = firstAccount != null ? firstAccount : secondAccount;

            if (onlyAccount != null) {
                synchronized (onlyAccount) {
                    return executeInsideLock();
                }
            }

            return executeInsideLock();
        }

        public void commit() {
            status = "committed";
        }

        public void rollback() {
            status = "rolled back";
        }

        public String toString() {
            return "Transaction[ID=" + transactionId
                    + ", Type=" + type
                    + ", Amount=" + amount
                    + ", Status=" + status + "]";
        }
    }
    static class TransactionThread extends Thread {
            private Transaction transaction;

            public TransactionThread(Transaction transaction) {
                this.transaction = transaction;
            }

            @Override
            public void run() {
                boolean success = transaction.executeSafely();

                if (success) {
                    transaction.commit();
                } else {
                    transaction.rollback();
                }

                logResult(transaction);
            }

            private static synchronized void logResult(Transaction transaction) {
                System.out.println(Thread.currentThread().getName()
                        + " -> " + transaction);
            }
        }
    // ===================== Bank =====================
    static class Bank {
        private Account[] accounts;
        private int accountCount;

        private Transaction[] transactions;
        private int transactionCount;

        public Bank() {
            accounts = new Account[10];
            accountCount = 0;

            transactions = new Transaction[10];
            transactionCount = 0;
        }

        public synchronized void addAccount(Account account) {
            if (accountCount == accounts.length) {
                Account[] newAccounts = new Account[accounts.length * 2];
                int j = 0;

                for (int i = 0; i < accounts.length; i++) {
                    if (accounts[i] != null) {
                        newAccounts[j] = accounts[i];
                        j++;
                    }
                }

                accounts = newAccounts;
                accountCount = j;
            }

            accounts[accountCount] = account;
            accountCount++;
        }

        public  synchronized void addTransaction(Transaction transaction) {
            if (transactionCount == transactions.length) {
                Transaction[] newTransactions = new Transaction[transactions.length * 2];

                for (int i = 0; i < transactions.length; i++) {
                    newTransactions[i] = transactions[i];
                }

                transactions = newTransactions;
            }

            transactions[transactionCount] = transaction;
            transactionCount++;
        }

        public void processTransactions() {
            Transaction[] batch;
            int count;

            synchronized (this) {
                count = transactionCount;
                batch = new Transaction[count];

                for (int i = 0; i < count; i++) {
                    batch[i] = transactions[i];
                    transactions[i] = null;
                }

                transactionCount = 0;
            }

            TransactionThread[] threads = new TransactionThread[count];

            for (int i = 0; i < count; i++) {
                if (batch[i] != null) {
                    threads[i] = new TransactionThread(batch[i]);
                    threads[i].setName("Transaction-Thread-" + (i + 1));
                    threads[i].start();
                }
            }

            for (int i = 0; i < count; i++) {
                if (threads[i] != null) {
                    try {
                        threads[i].join();
                    } catch (InterruptedException e) {
                        System.out.println("Transaction processing interrupted.");
                    }
                }
            }
        }

        public void printAccounts() {
            boolean found = false;

            for (int i = 0; i < accounts.length; i++) {
                if (accounts[i] != null) {
                    System.out.println(accounts[i]);
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No accounts found.");
            }
        }

        public synchronized  Account findAccount(String accountId) {
            for (int i = 0; i < accounts.length; i++) {
                if (accounts[i] != null && accounts[i].getAccountId().equals(accountId)) {
                    return accounts[i];
                }
            }

            return null;
        }
    }

    // ===================== TransactionSystem =====================
    static class TransactionSystem {

        static boolean check_id(Bank bank, String id) {
            return bank.findAccount(id) != null;
        }

        static boolean check_passward(Bank bank, String id, String passward) {
            Account acc = bank.findAccount(id);

            if (acc != null) {
                return acc.get_passward().equals(passward);
            }

            return false;
        }

        static String generateTransactionId() {
            return "TX-" + System.nanoTime();
        }

        static void delete_account(Bank bank, String id) {
            for (int i = 0; i < bank.accounts.length; i++) {
                if (bank.accounts[i] != null && bank.accounts[i].getAccountId().equals(id)) {
                    bank.accounts[i] = null;
                    System.out.println("Account deleted successfully.");
                    return;
                }
            }

            System.out.println("Dose not exist Account at ID :" + id);
        }

        static void Deposit(Bank bank, String account_id, double amount) {
            Account acc = bank.findAccount(account_id);

            if (acc == null) {
                System.out.println("Dose not exist Account at ID :" + account_id);
                return;
            }

            Transaction transaction = new Transaction(generateTransactionId(), "deposit", amount, null, acc);
            bank.addTransaction(transaction);

            System.out.println("Transaction added as pending.");
            System.out.println("Transaction ID : " + transaction.getTransactionId());
        }
        static void account_statement(Bank bank, String account_id) {
            Account acc = bank.findAccount(account_id);

            if (acc != null) {
                System.out.println("ID : " + acc.getAccountId());
                System.out.println("Name : " + acc.getOwner().getName());
                System.out.println("Customer Type : " + acc.getOwner().getClass().getSimpleName());
                System.out.println("Account Type : " + acc.getClass().getSimpleName());
                System.out.println("Balance : " + acc.getBalance());
                System.out.println("Active : " + acc.get_isactive());

                Customer owner = acc.getOwner();

                if (owner instanceof HybridCustomer) {
                    HybridCustomer hybrid = (HybridCustomer) owner;
                    System.out.println("National ID : " + hybrid.getNationalId());
                    System.out.println("Company Name : " + hybrid.getCompanyName());
                    System.out.println("Tax Number : " + hybrid.getTaxNumber());
                } else if (owner instanceof BusinessCustomer) {
                    BusinessCustomer business = (BusinessCustomer) owner;
                    System.out.println("National ID : " + business.getNationalId());
                    System.out.println("Company Name : " + business.getCompanyName());
                    System.out.println("Tax Number : " + business.getTaxNumber());
                } else if (owner instanceof IndividualCustomer) {
                    IndividualCustomer individual = (IndividualCustomer) owner;
                    System.out.println("National ID : " + individual.getNationalId());
                }

                if (acc instanceof SavingAccount) {
                    SavingAccount saving = (SavingAccount) acc;
                    System.out.println("Minimum Balance : " + saving.getMinimumBalance());
                } else if (acc instanceof DailyAccount) {
                    DailyAccount daily = (DailyAccount) acc;
                    System.out.println("Daily Limit : " + daily.getDailyLimit());
                    System.out.println("Withdrawn Today : " + daily.getWithdrawnToday());
                }
            } else {
                System.out.println("Dose not exist Account at ID :" + account_id);
            }
        }

        static void inactive_account(Bank bank, String account_id) {
            Account acc = bank.findAccount(account_id);

            if (acc != null) {
                acc.set_active(false);
                System.out.println("Account is now inactive.");
            } else {
                System.out.println("Dose not exist Account at ID :" + account_id);
            }
        }

        static void active_account(Bank bank, String account_id) {
            Account acc = bank.findAccount(account_id);

            if (acc != null) {
                acc.set_active(true);
                System.out.println("Account is now active.");
            } else {
                System.out.println("Dose not exist Account at ID :" + account_id);
            }
        }

        static void WithDraw(Bank bank, String account_id, double amount) {
            Account acc = bank.findAccount(account_id);

            if (acc == null) {
                System.out.println("Dose not exist Account at ID :" + account_id);
                return;
            }

            Transaction transaction = new Transaction(generateTransactionId(), "withdraw", amount, acc, null);
            bank.addTransaction(transaction);

            System.out.println("Transaction added as pending.");
            System.out.println("Transaction ID : " + transaction.getTransactionId());
        }

        static void Transfer(Bank bank, String account1_id, String account2_id, double amount) {
            if (account1_id.equals(account2_id)) {
                System.out.println("Cannot transfer to the same account.");
                return;
            }

            Account acc1 = bank.findAccount(account1_id);
            Account acc2 = bank.findAccount(account2_id);

            if (acc1 == null) {
                System.out.println("Dose not exist Account at ID :" + account1_id);
                return;
            }

            if (acc2 == null) {
                System.out.println("The account you want to transfer to does not exist.");
                return;
            }

            Transaction transaction = new Transaction(generateTransactionId(), "transfer", amount, acc1, acc2);
            bank.addTransaction(transaction);

            System.out.println("Transaction added as pending.");
            System.out.println("Transaction ID : " + transaction.getTransactionId());
        }

        static void printReason(Account acc, double amount) {
            if (amount <= 0) {
                System.out.println("Invalid amount.");
                return;
            }

            if (!acc.get_isactive()) {
                System.out.println("The account is not active.");
                return;
            }

            if (acc instanceof SavingAccount) {
                SavingAccount saving = (SavingAccount) acc;
                System.out.println("Saving account rule: balance after withdraw must stay >= "
                        + saving.getMinimumBalance());
            } else if (acc instanceof DailyAccount) {
                DailyAccount daily = (DailyAccount) acc;
                System.out.println("Daily account rule: total withdrawn today must stay <= "
                        + daily.getDailyLimit());
                System.out.println("Withdrawn today: " + daily.getWithdrawnToday());
            } else {
                System.out.println("The account balance is not sufficient.");
            }
        }
    }

    // ===================== Input Helpers =====================
    static String readText(Scanner input, String message) {
        String value;

        do {
            System.out.print(message);
            value = input.nextLine().trim();

            if (value.length() == 0) {
                System.out.println("This value is required.");
            }
        } while (value.length() == 0);

        return value;
    }

    static int readIntInRange(Scanner input, String message, int min, int max) {
        int value;

        while (true) {
            System.out.print(message);

            if (input.hasNextInt()) {
                value = input.nextInt();
                input.nextLine();

                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                input.nextLine();
            }

            System.out.println("Invalid number. Please enter a number from " + min + " to " + max + ".");
        }
    }

    static double readDouble(Scanner input, String message, double minValue) {
        double value;

        while (true) {
            System.out.print(message);

            if (input.hasNextDouble()) {
                value = input.nextDouble();
                input.nextLine();

                if (value >= minValue) {
                    return value;
                }
            } else {
                input.nextLine();
            }

            System.out.println("Invalid amount. Please enter a value >= " + minValue + ".");
        }
    }

    static Customer createCustomerFromInput(Scanner input, String id, String name) {
        System.out.println("Choose customer type:");
        System.out.println("1. Individual Customer");
        System.out.println("2. Business Customer");
        System.out.println("3. Hybrid Customer");

        int customerType = readIntInRange(input, "Enter customer type number: ", 1, 3);

        if (customerType == 1) {
            String nationalId = readText(input, "Enter National ID: ");
            return new IndividualCustomer(id, name, nationalId);
        } else if (customerType == 2) {
            String nationalId = readText(input, "Enter National ID: ");
            String companyName = readText(input, "Enter Company Name: ");
            String taxNumber = readText(input, "Enter Tax Number: ");
            return new BusinessCustomer(id, name, nationalId, companyName, taxNumber);
        } else {
            String nationalId = readText(input, "Enter National ID: ");
            String companyName = readText(input, "Enter Company Name: ");
            String taxNumber = readText(input, "Enter Tax Number: ");
            return new HybridCustomer(id, name, nationalId, companyName, taxNumber);
        }
    }

    static Account createAccountFromInput(Scanner input, String id, String passward, Customer customer) {
        double initialBalance = readDouble(input, "Enter initial balance: ", 0);

        System.out.println("Choose account type:");
        System.out.println("1. General Account");
        System.out.println("2. Saving Account");
        System.out.println("3. Daily Account");

        int accountType = readIntInRange(input, "Enter account type number: ", 1, 3);

        if (accountType == 1) {
            return new GeneralAccount(id, initialBalance, customer, passward, true);
        } else if (accountType == 2) {
            double minimumBalance;

            while (true) {
                minimumBalance = readDouble(input, "Enter minimum balance for saving account: ", 0);

                if (initialBalance >= minimumBalance) {
                    break;
                }

                System.out.println("Initial balance must be greater than or equal to minimum balance.");
            }

            return new SavingAccount(id, initialBalance, customer, passward, true, minimumBalance);
        } else {
            double dailyLimit = readDouble(input, "Enter daily withdraw limit: ", 1);
            return new DailyAccount(id, initialBalance, customer, passward, true, dailyLimit);
        }
    }

    static boolean login(Bank bank, Scanner input, String id) {
        if (TransactionSystem.check_id(bank, id)) {
            String passward = readText(input, "Enter your passward: ");

            if (TransactionSystem.check_passward(bank, id, passward)) {
                return true;
            } else {
                System.out.println("Wrong passward.");
                return false;
            }
        } else {
            System.out.println("Please check your id.");
            return false;
        }
    }

    static void run100ClientsSimulation(Bank bank) {
            Customer c1 = new IndividualCustomer("C1", "Client One", "N1");
            Customer c2 = new IndividualCustomer("C2", "Client Two", "N2");
            Customer c3 = new IndividualCustomer("C3", "Client Three", "N3");

            if (bank.findAccount("A1") == null) {
                bank.addAccount(new GeneralAccount("A1", 10000, c1, "123", true));
            }

            if (bank.findAccount("A2") == null) {
                bank.addAccount(new GeneralAccount("A2", 10000, c2, "123", true));
            }

            if (bank.findAccount("A3") == null) {
                bank.addAccount(new DailyAccount("A3", 10000, c3, "123", true, 5000));
            }

            Account a1 = bank.findAccount("A1");
            Account a2 = bank.findAccount("A2");
            Account a3 = bank.findAccount("A3");

            for (int i = 1; i <= 100; i++) {
                Transaction transaction;

                if (i % 3 == 0) {
                    transaction = new Transaction(
                            TransactionSystem.generateTransactionId(),
                            "transfer",
                            50,
                            a1,
                            a2
                    );
                } else if (i % 3 == 1) {
                    transaction = new Transaction(
                            TransactionSystem.generateTransactionId(),
                            "withdraw",
                            30,
                            a3,
                            null
                    );
                } else {
                    transaction = new Transaction(
                            TransactionSystem.generateTransactionId(),
                            "deposit",
                            40,
                            null,
                            a2
                    );
                }

                bank.addTransaction(transaction);
            }

            System.out.println("100 client transactions added.");
            bank.processTransactions();

            System.out.println("Final account states:");
            bank.printAccounts();
        }
        static void askToProcessPendingTransactions(Bank bank, Scanner input) {
        System.out.println("Do you want to process pending transactions now?");
        System.out.println("1. Yes");
        System.out.println("2. No");

        int choice = readIntInRange(input, "Enter choice: ", 1, 2);

        if (choice == 1) {
            bank.processTransactions();
            System.out.println("Pending transactions processed.");
        } else {
            System.out.println("Transaction will remain pending.");
        }
    }
    // ===================== main =====================
    public static void main(String args[]) {
        boolean done = true;
        Scanner input = new Scanner(System.in);
        Bank bank = new Bank();

        System.out.println("Welcome to the Islamic Bank");

        do {
            System.out.println();
            System.out.println("Choose the number of the operation you want to perform:");
            System.out.println("1. Creation account.");
            System.out.println("2. Withdraw money from account.");
            System.out.println("3. Depositing money into the account.");
            System.out.println("4. Transfer money to another account.");
            System.out.println("5. Account statement.");
            System.out.println("6. Delete account.");
            System.out.println("7. Set Activation state.");
            System.out.println("8. Print all accounts.");
            System.out.println("9. Process pending transactions.");
            System.out.println("10. Run 100 clients simulation.");
            System.out.println("11. Exit.");
            int operation = readIntInRange(input, "Enter operation number: ", 1, 11);

            switch (operation) {
                case 1:
                    boolean done_creation = false;

                    do {
                        String id = readText(input, "Enter ID for your account: ");

                        if (TransactionSystem.check_id(bank, id)) {
                            System.out.println("Choose another id.");
                            continue;
                        }

                        String passward = readText(input, "Enter Passward: ");
                        String confirm_passward = readText(input, "Confirm Passward: ");

                        if (!passward.equals(confirm_passward)) {
                            System.out.println("Please check your passward.");
                            continue;
                        }

                        String name = readText(input, "Your name: ");

                        Customer customer = createCustomerFromInput(input, id, name);
                        Account your_account = createAccountFromInput(input, id, passward, customer);

                        bank.addAccount(your_account);
                        done_creation = true;

                        System.out.println("Done creation.");
                        System.out.println("Customer Type: " + customer.getClass().getSimpleName());
                        System.out.println("Account Type: " + your_account.getClass().getSimpleName());
                    }
                    while (!done_creation);
                    break;

                case 2:
                    String id_withdraw = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_withdraw)) {
                        double amount = readDouble(input, "Enter amount: ", 0.01);
                        TransactionSystem.WithDraw(bank, id_withdraw, amount);
                        askToProcessPendingTransactions(bank, input);
                    }
                    break;

                case 3:
                    String id_deposit = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_deposit)) {
                        double amount = readDouble(input, "Enter amount: ", 0.01);
                        TransactionSystem.Deposit(bank, id_deposit, amount);
                        askToProcessPendingTransactions(bank, input);
                    }
                    break;

                case 4:
                    String id_from = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_from)) {
                        String id_to = readText(input, "Enter the account ID number you want to transfer to: ");

                        if (TransactionSystem.check_id(bank, id_to)) {
                            double amount = readDouble(input, "Enter amount: ", 0.01);
                            TransactionSystem.Transfer(bank, id_from, id_to, amount);
                            askToProcessPendingTransactions(bank, input);
                        } else {
                            System.out.println("The account ID number you want to send to does not exist.");
                        }
                    }
                    break;

                case 5:
                    String id_check = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_check)) {
                        TransactionSystem.account_statement(bank, id_check);
                    }
                    break;

                case 6:
                    String id_delete = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_delete)) {
                        TransactionSystem.delete_account(bank, id_delete);
                    }
                    break;

                case 7:
                    System.out.println("Choose the state:");
                    System.out.println("1. Active");
                    System.out.println("2. Inactive");

                    int state_number = readIntInRange(input, "Enter state number: ", 1, 2);
                    boolean state = state_number == 1;

                    String id_active = readText(input, "Enter ID account: ");

                    if (login(bank, input, id_active)) {
                        if (state) {
                            TransactionSystem.active_account(bank, id_active);
                        } else {
                            TransactionSystem.inactive_account(bank, id_active);
                        }
                    }
                    break;

                case 8:
                    bank.printAccounts();
                    break;
                case 9:
                    bank.processTransactions();
                    System.out.println("All pending transactions processed.");
                    break;
                case 10:
                    run100ClientsSimulation(bank);
                    break;
                case 11:
                    done = false;
                    System.out.println("Thank You");
                    break;

                default:
                    System.out.println("invalid number");
            }
        }
        while (done);
    }
}