package examples.movie;

import ioc.ApplicationContext;

public class MainMovieSetterApp {
    public static void main(String[] args) throws Exception {
        ApplicationContext ctx = new ApplicationContext("components.xml");
        MovieListerSetter setterLister = (MovieListerSetter) ctx.getBean("movieListerSetter");
        setterLister.list("Comedy");
    }
}
