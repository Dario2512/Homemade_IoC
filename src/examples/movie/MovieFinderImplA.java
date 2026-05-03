package examples.movie;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MovieFinderImplA implements MovieFinder {
    private final DatabaseAccess db;

    private static final Map<String, List<String>> moviesByGenre = new HashMap<>();

    static {
        moviesByGenre.put("Comedy", Arrays.asList("The Grand Budapest Hotel", "Groundhog Day", "Monty Python and the Holy Grail"));
        moviesByGenre.put("Action", Arrays.asList("Mad Max: Fury Road", "John Wick", "Die Hard"));
        moviesByGenre.put("Drama", Arrays.asList("The Shawshank Redemption", "Pulp Fiction", "Inception"));
        moviesByGenre.put("Horror", Arrays.asList("The Shining", "Get Out", "Hereditary"));
    }

    public MovieFinderImplA(DatabaseAccess db) {
        this.db = db;
    }

    @Override
    public List<String> findByGenre(String genre) {
        // Simulate database query (still uses dependencies for demo)
        String q = "SELECT * FROM movies WHERE genre='" + genre + "'";
        String r = db.query(q);
        
        // Return actual movies for the genre, or empty list if not found
        List<String> movies = moviesByGenre.getOrDefault(genre, Arrays.asList());
        if (!movies.isEmpty()) {
            System.out.println("Database query result: " + r);
        }
        return movies;
    }
}
