/**
 * Why: the Client stores its unique id and a simple PIN (int) like the UML.
 * How: pinMatch returns boolean exactly as specified in the diagram.
 */
public class Client {
    private int ID;   // {unique} is enforced by Bank when adding clients
    private int PIN;

    public Client(int id, int pin) {
        this.ID = id;
        this.PIN = pin;
    }

    public int getID() { return ID; }
    public int getPIN() { return PIN; }

    public boolean pinMatch(int pin) {
        return this.PIN == pin;
    }

    @Override
    public String toString() {
        return "Client{id=" + ID + "}";
    }
}
