import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

public class TestRatingMatrix {
    @Test
    public void testGetUserCount() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();

        Map<String, Double> ratings = new TreeMap<>();
        ratings.put("SongA", 1.0);

        normalized.put("Eddie", ratings);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        assertEquals(1, matrix.getUserCount());
    }
    @Test
    public void testGetSongIndex() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();

        Map<String, Double> ratings = new TreeMap<>();
        ratings.put("SongA", 1.0);

        normalized.put("Eddie", ratings);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        assertEquals(0, matrix.getSongIndex("SongA"));
    }
    @Test 
    public void testGetSongProfile() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();

        ratings.put("SongA", 1.0);
        normalized.put("Bob", ratings);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        SongProfile song = matrix.getSongProfile("SongA");

        assertEquals("SongA", song.getId());
    }
    @Test 
    public void testGetUserProfile() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();

        ratings.put("SongA", 1.0);
        normalized.put("Bob", ratings);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        UserProfile user = matrix.getUserProfile("Bob");

        assertEquals("Bob", user.getId());
    }
    @Test 
    public void testGetSongIndexException() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();

        normalized.put("Bob", new TreeMap<>());

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertThrows(IllegalArgumentException.class, () -> matrix.getSongIndex("NotARealSong"));
    }
    @Test 
    public void testGetUserIndexException() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();

        normalized.put("Bob", new TreeMap<>());

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertThrows(IllegalArgumentException.class, () -> matrix.getUserIndex("NotARealUser"));
    }
    @Test 
    public void testGetSongCount() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();

        ratings.put("Song1", 1.0);
        ratings.put("Song2", 2.0);

        normalized.put("Bob", ratings);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertEquals(2, matrix.getSongCount());
    }
    @Test 
    public void testGetUsers() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();

        normalized.put("Bob", new TreeMap<>());

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertEquals("Bob", matrix.getUsers().get(0));
    }
    @Test 
    public void testGetSongs() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();

        ratings.put("Song1", 1.0);
        normalized.put("Bob", ratings);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertEquals("Song1", matrix.getSongs().get(0));
    }

    @Test 
    public void testGetRating() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();
        normalized.put("Bob", ratings);
        ratings.put("Song A", 1.5);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertEquals(1.5, matrix.getRating(0, 0));
    }

    @Test
    public void noMissingRatings() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> bob = new TreeMap<>();
        Map<String, Double> fred = new TreeMap<>();

        bob.put("SongA", 1.0);
        fred.put("SongA", 2.0);

        normalized.put("Bob", bob);
        normalized.put("Fred", fred);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertFalse(matrix.hasMissingRatings());
    }

    @Test 
    public void hasMissingRatings() {
        Map<String, Map<String, Double>> normalized = new TreeMap<>();
        Map<String, Double> bob = new TreeMap<>();
        bob.put("Song A", 1.0);
        Map<String,Double> fred = new TreeMap<>();
        fred.put("Song B", 2.0);
        normalized.put("Bob", bob);
        normalized.put("Fred", fred);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        assertTrue(matrix.hasMissingRatings());
    }
}
