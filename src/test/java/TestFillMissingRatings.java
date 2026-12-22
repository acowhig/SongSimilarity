import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

public class TestFillMissingRatings {
    @Test
    public void testWeightedAverage() {
        FillMissingRatings filler = new FillMissingRatings();
        double result = filler.weightedAverage(4.0, 2.0, 3, 1);

        assertEquals(4.0, result);
    }

    @Test
    public void testGetSongMean() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> matrix = new TreeMap<>();
        matrix.put("User 1", Map.of("Song A", 4.0));
        matrix.put("User 2", Map.of("Song A", 2.0));

        assertEquals(3.0, filler.getSongMean(matrix, "Song A"));
    }

    @Test
    public void getUserMean() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> matrix = new TreeMap<>();
        matrix.put("User 1", Map.of("Song A", 2.0, "Song B", 4.0));

        assertEquals(3.0, filler.getUserMean(matrix, "User 1"));
    }

    @Test
    public void testGetSongRatings() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> matrix = new TreeMap<>();
        matrix.put("User 1", Map.of("Song A", 1.0));
        matrix.put("User 2", Map.of("Song B", 2.0));

        assertEquals(1, filler.getNumSongRatings(matrix, "Song B"));
    }

    @Test
    public void testGetNumUserRatings() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> matrix = new TreeMap<>();
        matrix.put("User 1", Map.of("Song A", 1.0, "Song B", 2.0, "Song C", 3.0));

        assertEquals(3, filler.getNumUserRatings(matrix, "User 1"));
    }

    @Test
    public void testFillMissingRatingsUsesOriginalRating() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> original = new TreeMap<>();
        Map<String, Double> user1 = new TreeMap<>();
        user1.put("Song A", 5.0);
        original.put("User 1", user1);
        Map<String, Map<String, Double>> predicted = new TreeMap<>();
        predicted.put("User 1", new TreeMap<>());
        Map<String, Map<String, Double>> result = filler.fillMissingRatings(original, predicted);

        assertEquals(5.0, result.get("User 1").get("Song A"));
    }

    @Test
    public void testFillMissingRatingsUsesPrediction() {
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> original = new TreeMap<>();
        Map<String, Double> user1 = new TreeMap<>();
        user1.put("Song A", 5.0);
        original.put("User 1", user1);
        Map<String, Map<String, Double>> predicted = new TreeMap<>();
        Map<String, Double> predictions = new TreeMap<>();
        predictions.put("Song A", 4.0);
        predicted.put("User 1", predictions);
        Map<String, Map<String, Double>> result = filler.fillMissingRatings(original, predicted);

        assertEquals(5.0, result.get("User 1").get("Song A"));
    }
}
