import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;


public class Bank {
    private Client loggedInClient; // exactly as in UML
    private Map<Client, List<Account>> clientAccountMap = new HashMap<>();

    // --- small helpers (not in UML) to make demo/testing straightforward ---
    public Account findAccount(int clientId, String accountNumber) {
        Client c = findClientById(clientId);
        if (c == null) return null;
        List<Account> list = clientAccountMap.get(c);
        if (list == null) return null;
        for (Account a : list) {
            if (a.getAccountNumber().equals(accountNumber)) return a;
        }
        return null;
    }
    // ----------------------------------------------------------------------

    // UML says addClient(clientID:int): boolean. We'll create Client with default PIN=0000 (int 0).
    public boolean addClient(int clientID) {
        if (clientID <= 0) {
            System.out.println("Add client failed: id must be positive.");
            return false;
        }
        if (findClientById(clientID) != null) {
            System.out.println("Add client failed: id already exists.");
            return false;
        }
        Client c = new Client(clientID, 0); // default PIN = 0000
        clientAccountMap.put(c, new ArrayList<>());
        System.out.println("Client added: " + clientID + " (PIN default = 0000)");
        return true;
    }

    // UML signature has no parameter -> interpret as "remove the currently logged-in client".
    public boolean removeClient() {
        if (loggedInClient == null) {
            System.out.println("Remove client failed: no logged-in client.");
            return false;
        }
        List<Account> list = clientAccountMap.get(loggedInClient);
        for (Account a : list) {
            if (a.getBalance() != 0.0) {
                System.out.println("Remove client failed: some accounts are not zero.");
                return false;
            }
        }
        clientAccountMap.remove(loggedInClient);
        System.out.println("Client removed: " + loggedInClient.getID());
        loggedInClient = null;
        return true;
    }

    public boolean login(int id, int pin) {
        Client c = findClientById(id);
        if (c == null) {
            System.out.println("Login failed: client not found.");
            return false;
        }
        // How: enforce "one client at a time" rule: a new login logs out the previous user.
        if (!c.pinMatch(pin)) {
            System.out.println("Login failed: wrong PIN.");
            return false;
        }
        if (loggedInClient != null && loggedInClient.getID() != id) {
            System.out.println("Previous user logged out automatically.");
        }
        loggedInClient = c;
        System.out.println("Login ok. Active client = " + id);
        return true;
    }

    public boolean logout() {
        if (loggedInClient == null) {
            System.out.println("No one is logged in.");
            return false;
        }
        System.out.println("Logout ok. Client " + loggedInClient.getID() + " signed out.");
        loggedInClient = null;
        return true;
    }

    // UML: addAccount(accountNumber:String): boolean; it acts on the logged-in client.
    // default account type = "green" (extension still satisfied; see overloaded addAccount below).
    public boolean addAccount(String accountNumber) {
        return addAccount(accountNumber, "green");
    }

    // How: simple overload to support the extension types explicitly.
    public boolean addAccount(String accountNumber, String type) {
        if (loggedInClient == null) {
            System.out.println("Add account failed: no active client.");
            return false;
        }
        if (accountNumber == null || accountNumber.isEmpty()) {
            System.out.println("Add account failed: empty account number.");
            return false;
        }
        List<Account> list = clientAccountMap.get(loggedInClient);
        for (Account a : list) {
            if (a.getAccountNumber().equals(accountNumber)) {
                System.out.println("Add account failed: duplicate account number.");
                return false;
            }
        }
        list.add(new Account(accountNumber, type));
        System.out.println("Account added to client " + loggedInClient.getID()
                + ": " + accountNumber + " (" + type.toLowerCase() + ")");
        return true;
    }

    public boolean removeAccount(String accountNumber) {
        if (loggedInClient == null) {
            System.out.println("Remove account failed: no active client.");
            return false;
        }
        List<Account> list = clientAccountMap.get(loggedInClient);
        Account target = null;
        for (Account a : list) if (a.getAccountNumber().equals(accountNumber)) target = a;

        if (target == null) {
            System.out.println("Remove account failed: not found.");
            return false;
        }
        if (target.getBalance() != 0.0) {
            System.out.println("Remove account failed: balance must be zero.");
            return false;
        }
        list.remove(target);
        System.out.println("Account removed: " + accountNumber);
        return true;
    }

    public void showAccounts() {
        if (loggedInClient == null) {
            System.out.println("No active client.");
            return;
        }
        List<Account> list = clientAccountMap.get(loggedInClient);
        if (list == null || list.isEmpty()) {
            System.out.println("No accounts for client " + loggedInClient.getID());
            return;
        }
        for (Account a : list) a.getOverview();
    }

    // UML requires transfer(Account, Account, double): boolean.
    public boolean transfer(Account sourceAccount, Account destinationAccount, double amount) {
        if (sourceAccount == null || destinationAccount == null) {
            System.out.println("Transfer failed: null account reference.");
            return false;
        }
        if (amount <= 0) {
            System.out.println("Transfer failed: amount must be positive.");
            return false;
        }
        if (loggedInClient == null) {
            System.out.println("Transfer failed: no active client.");
            return false;
        }
        // the source must belong to the currently logged-in client (single-session rule).
        if (!accountBelongsToClient(sourceAccount, loggedInClient)) {
            System.out.println("Transfer failed: source account is not owned by active client.");
            return false;
        }

        boolean okWithdraw = sourceAccount.withdraw(amount);
        if (!okWithdraw) {
            System.out.println("Transfer denied at source.");
            return false;
        }
        boolean okDeposit = destinationAccount.deposit(amount);
        if (!okDeposit) {
            sourceAccount.deposit(amount);
            System.out.println("Transfer failed at destination, rolled back.");
            return false;
        }
        System.out.println("Transfer ok.");
        return true;
    }

    // ----- private helpers -----
    private Client findClientById(int id) {
        for (Client c : clientAccountMap.keySet()) {
            if (c.getID() == id) return c;
        }
        return null;
    }

    private boolean accountBelongsToClient(Account a, Client c) {
        List<Account> list = clientAccountMap.get(c);
        if (list == null) return false;
        for (Account x : list) if (x == a) return true; // same reference
        return false;
    }
}
