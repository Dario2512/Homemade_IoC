package examples.movie;

public class NetworkCommunicator {
    public NetworkCommunicator() {
    }

    public String send(String req) {
        return "network-response-for:" + req;
    }
}
