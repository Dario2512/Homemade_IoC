package examples.notify;

public class Notifier {
    private final MessageSender sender;

    public Notifier(MessageSender sender) {
        this.sender = sender;
    }

    public void notifyUser(String user, String message) {
        sender.send(user, message);
    }
}
