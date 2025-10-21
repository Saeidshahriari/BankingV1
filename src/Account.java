/**
 * UML : balance (double), accountNumber (String),
 *      deposit/withdraw return boolean and also print what happened.
 * add a very simple "accountType" to support the extension:
 *      "green" (>=0), "black" (>= -4000), "gold" (unlimited negative).
 */
public class Account {
    private double balance;
    final String accountNumber;
    final String accountType; // "green" | "black" | "gold"

    // default to "green" if caller doesn't pass a type.
    public Account(String accountNumber) {
        this(accountNumber, "green");
    }

    // minimal normalization for the three allowed types.
    public Account(String accountNumber, String type) {
        this.accountNumber = accountNumber;
        if (type == null) type = "green";
        String t = type.toLowerCase();
        if (!t.equals("green") && !t.equals("black") && !t.equals("gold")) t = "green";
        this.accountType = t;
        this.balance = 0.0;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getAccountType() { return accountType; }

    // return boolean (UML) so Bank/Main can know success
    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit failed: amount must be positive.");
            return false;
        }
        balance = balance + amount;
        System.out.println("Deposit ok. New balance = " + balance);
        return true;
    }

    // enforce the extension limits based on accountType.
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdraw failed: amount must be positive.");
            return false;
        }
        double after = balance - amount;

        boolean allowed = false;
        if (accountType.equals("green")) {
            allowed = after >= 0.0;
        } else if (accountType.equals("black")) {
            allowed = after >= -4000.0;
        } else { // gold
            allowed = true; // unlimited negative
        }

        if (!allowed) {
            System.out.println("Withdraw denied for type=" + accountType + ". Requested=" + amount);
            return false;
        }
        balance = after;
        System.out.println("Withdraw ok. New balance = " + balance);
        return true;
    }

    // Why: UML says void; print a one-line overview.
    public void getOverview() {
        System.out.println("Account " + accountNumber + " | Type=" + accountType + " | Balance=" + balance);
    }
}
