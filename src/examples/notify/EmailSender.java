package examples.notify;

public class EmailSender implements MessageSender {
    private final TemplateRenderer renderer;

    public EmailSender(TemplateRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void send(String to, String message) {
        String body = renderer.render("Email: {data}", message);
        System.out.println("Sending EMAIL to " + to + ": " + body);
    }
}
