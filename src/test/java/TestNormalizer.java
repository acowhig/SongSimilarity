import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

public class TestNormalizer {
    @Test
    public void testPositiveZScore() {
        assertEquals(1.0, Normalizer.zScore(6,4,2), 0.001);
    }
    @Test
    public void testNegativeZScore() {
        assertEquals(-1.0, Normalizer.zScore(2,4,2), 0.001);
    }
    @Test
    public void testExceptionZScore() {
        assertThrows(IllegalArgumentException.class, () -> Normalizer.zScore(5,5,0));
    }
    @Test 
    public void testNormalizeDoubleRatings() {
        Map<String, Map<String, Double>> users = new TreeMap<>();
        Map<String, Double> ratings = new TreeMap<>();

        ratings.put("SongA", 1.0);
        ratings.put("SongB", 5.0);
        users.put("Bob", ratings);

        Map<String,Map<String, Double>> normalized = Normalizer.normalizeDouble(users);

        assertEquals(-1.0, normalized.get("Bob").get("SongA"), 0.01);
        assertEquals(1.0, normalized.get("Bob").get("SongB"), 0.01);
    }

    @Test 
    public void testZeroZScore() {
        assertEquals(0.0, Normalizer.zScore(4, 4, 2), 0.001);
    }

    @Test 
    public void testNormalizeIntegerRatings() {
        Map<String, Map<String, Integer>> users = new TreeMap<>();
        Map<String, Integer> ratings = new TreeMap<>();
        ratings.put("Song A", 1);
        ratings.put("Song B", 5);
        users.put("Bob", ratings);
        Map<String, Map<String, Double>> normalized = Normalizer.normalize(users);

        assertEquals(-1.0, normalized.get("Bob").get("Song A"), 0.01);
        assertEquals(1.0, normalized.get("Bob").get("Song B"), 0.01);
    }

    public void testNormalizeBySong() {
        Map<String, Map<String, Double>> users = new TreeMap<>();
        Map<String, Double> user1 = new TreeMap<>();
        user1.put("Song A", 1.0);
        user1.put("Song B", 5.0);
        Map<String, Double> user2 = new TreeMap<>();
        user2.put("Song A", 5.0);
        user2.put("Song B", 1.0);
        users.put("User 1", user1);
        users.put("User 2", user2);
        Map<String, Map<String, Double>> normalized = Normalizer.normalizeBySong(users);

        assertEquals(-1.0, normalized.get("User 1").get("Song A"), 0.01);
        assertEquals(1.0, normalized.get("User 2").get("Song A"), 0.01);
    }

    public void testNormalizeBySongIgnoresNaN() {
        Map<String, Map<String, Double>> users = new TreeMap<>();
        Map<String, Double> user1 = new TreeMap<>();
        user1.put("Song A", Double.NaN);
        Map<String, Double> user2 = new TreeMap<>();
        user2.put("Song A", 5.0);
        users.put("User 1", user1);
        users.put("User 2", user2);
        Map<String, Map<String, Double>> normalized = Normalizer.normalizeBySong(users);

        assertEquals(0.0, normalized.get("User 2").get("Song A"), 0.01);
    }
}
