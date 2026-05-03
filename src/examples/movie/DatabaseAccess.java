package examples.movie;

public class DatabaseAccess {
    private final NetworkCommunicator net;

    public DatabaseAccess(NetworkCommunicator net) {
        this.net = net;
    }

    public String query(String q) {
        return "DB(" + net.send(q) + ")-result";
    }
}
