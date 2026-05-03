package examples.movie;

import java.util.List;

public class MovieLister {
    private final MovieFinder finder;

    public MovieLister(MovieFinder finder) {
        this.finder = finder;
    }

    public void list(String genre) {
        List<String> movies = finder.findByGenre(genre);
        System.out.println("Movies for genre '" + genre + "':");
        for (String m : movies) System.out.println(" - " + m);
    }
}
