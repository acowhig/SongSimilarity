import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class TestEuclideanSimilarity {
    @Test
    public void testDistanceSameValues() {
        SongProfile song1 = new SongProfile("song1", List.of(3.0));
        SongProfile song2 = new SongProfile("song2", List.of(3.0));

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertEquals(0.0, similarity.distance(song1, song2));
    }

    @Test
    public void testDistanceDifferentValues() {
        SongProfile song1 = new SongProfile("song1", List.of(3.0));
        SongProfile song2 = new SongProfile("song2", List.of(1.0));

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertEquals(2.0, similarity.distance(song1, song2));
    }

    @Test
    public void testDistanceDifferentLengths() {
        SongProfile song1 = new SongProfile("song1", List.of(1.0, 2.0));
        SongProfile song2 = new SongProfile("song2", List.of(1.0));

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertThrows(IllegalArgumentException.class, () -> similarity.distance(song1, song2));
    }

    @Test
    public void testDistanceNoSharedRatings() {
        SongProfile song1 = new SongProfile("song1", List.of(Double.NaN));
        SongProfile song2 = new SongProfile("song2", List.of(Double.NaN));

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertTrue(Double.isNaN(similarity.distance(song1, song2)));
    }

    @Test
    public void testDistanceSingleSharedRating() {
        SongProfile song1 = new SongProfile("Song A", List.of(Double.NaN, 2.0));
        SongProfile song2 = new SongProfile("Song B", List.of(5.0, 5.0));
        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertEquals(3.0, similarity.distance(song1, song2), 0.0001);
    }

    @Test
    public void testDistanceMultipleValues() {
        SongProfile song1 = new SongProfile("song1", List.of(1.0, 3.0));
        SongProfile song2 = new SongProfile("song2", List.of(2.0, 4.0));

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        assertEquals(Math.sqrt(2), similarity.distance(song1, song2), 0.0001);
    }
}
