/**
 * show a tiny end-to-end flow with the exact UML and the extension types.
 * create two clients (PIN=0000 by default), add accounts, deposit/withdraw, transfer.
 */
public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();

        System.out.println("=== Add clients ===");
        bank.addClient(1);
        bank.addClient(2);

        System.out.println("\n=== Login #1 and add GREEN + BLACK accounts ===");
        bank.login(1, 0);                    // default PIN 0000
        bank.addAccount("BE-111", "green");  // standard (>= 0)
        bank.addAccount("BE-112", "black");  // premium (>= -4000)
        bank.showAccounts();

        System.out.println("\n=== Switch to client #2 and add GOLD account ===");
        bank.login(2, 0);                    // auto-logs out #1
        bank.addAccount("BE-221", "gold");   // unlimited negative
        bank.showAccounts();

        System.out.println("\n=== Deposit to GOLD and transfer to GREEN ===");
        Account acc221 = bank.findAccount(2, "BE-221");
        acc221.deposit(1000.0);
        Account acc111 = bank.findAccount(1, "BE-111");

        // Must be logged in as the source owner:
        bank.login(2, 0);
        bank.transfer(acc221, acc111, 250.50);

        System.out.println("\n=== Check both sides ===");
        bank.showAccounts();    // client #2
        bank.logout();
        bank.login(1, 0);
        bank.showAccounts();    // client #1

        System.out.println("\n=== Test limits ===");
        Account green = bank.findAccount(1, "BE-111");
        green.withdraw(10000.0);           // should be denied for GREEN
        Account black = bank.findAccount(1, "BE-112");
        black.deposit(100.0);
        black.withdraw(3000.0);            // ok
        black.withdraw(2000.0);            // denied if beyond -4000
        bank.showAccounts();
    }
}
