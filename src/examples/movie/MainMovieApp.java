package examples.movie;

import ioc.ApplicationContext;

public class MainMovieApp {
    public static void main(String[] args) throws Exception {
        ApplicationContext ctx = new ApplicationContext("components.xml");
        MovieLister lister = ctx.getBean(MovieLister.class);
        lister.list("Horror");
    }
}
