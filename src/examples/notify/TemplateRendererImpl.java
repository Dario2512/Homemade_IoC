package examples.notify;

public class TemplateRendererImpl implements TemplateRenderer {
    public TemplateRendererImpl() {
    }

    @Override
    public String render(String template, String data) {
        return template.replace("{data}", data);
    }
}
