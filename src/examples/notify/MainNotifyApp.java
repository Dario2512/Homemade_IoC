package examples.notify;

import ioc.ApplicationContext;

public class MainNotifyApp {
    public static void main(String[] args) throws Exception {
        ApplicationContext ctx = new ApplicationContext("components.xml");
        Notifier notifier = ctx.getBean(Notifier.class);
        notifier.notifyUser("dario@gmail.com", "Hello Darioooo!");
    }
}
