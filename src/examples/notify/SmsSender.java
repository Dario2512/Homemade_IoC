package examples.notify;

public class SmsSender implements MessageSender {
    private final TemplateRenderer renderer;

    public SmsSender(TemplateRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void send(String to, String message) {
        String body = renderer.render("SMS: {data}", message);
        System.out.println("Sending SMS to " + to + ": " + body);
    }
}
