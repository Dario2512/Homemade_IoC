package examples.movie;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MovieFinderImplB implements MovieFinder {
    private final DatabaseAccess db;

    private static final Map<String, List<String>> moviesByGenre = new HashMap<>();

    static {
        moviesByGenre.put("Comedy", Arrays.asList("Airplane!", "The Hangover", "Superbad"));
        moviesByGenre.put("Action", Arrays.asList("The Dark Knight", "Gladiator", "The Matrix"));
        moviesByGenre.put("Drama", Arrays.asList("Forrest Gump", "The Godfather", "Schindler's List"));
        moviesByGenre.put("Horror", Arrays.asList("Psycho", "The Exorcist", "Halloween"));
    }

    public MovieFinderImplB(DatabaseAccess db) {
        this.db = db;
    }

    @Override
    public List<String> findByGenre(String genre) {
        // Simulate database query (still uses dependencies for demo)
        String q = "FIND genre=" + genre;
        String r = db.query(q);
        
        // Return actual movies for the genre, or empty list if not found
        List<String> movies = moviesByGenre.getOrDefault(genre, Arrays.asList());
        if (!movies.isEmpty()) {
            System.out.println("Database query result: " + r);
        }
        return movies;
    }
}
