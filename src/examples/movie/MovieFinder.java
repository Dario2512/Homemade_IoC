package examples.movie;

import java.util.List;

public interface MovieFinder {
    List<String> findByGenre(String genre);
}
