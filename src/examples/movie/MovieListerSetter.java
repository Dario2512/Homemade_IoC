package examples.movie;

import java.util.List;

public class MovieListerSetter {
    private MovieFinder finder;

    public MovieListerSetter() {
    }

    public void setFinder(MovieFinder finder) {
        this.finder = finder;
    }

    public void list(String genre) {
        List<String> movies = finder.findByGenre(genre);
        System.out.println("(setter) Movies for genre '" + genre + "':");
        for (String m : movies) System.out.println(" - " + m);
    }
}
