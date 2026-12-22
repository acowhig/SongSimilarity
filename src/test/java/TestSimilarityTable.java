import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

public class TestSimilarityTable {
    @Test
    public void testSimilarityTableSize() {
        SongProfile song1 = new SongProfile("Song1", List.of(1.0));
        SongProfile song2 = new SongProfile("Song2", List.of(2.0));
        SimilarityTable<SongProfile> table = new SimilarityTable<>(List.of(song1, song2), new EuclideanSimilarity());

        table.makeSimilarityTable();

        assertEquals(2, table.getItems().size());
    }

    @Test 
    public void testDistanceToSelf() {
        SongProfile song1 = new SongProfile("Song A", List.of(1.0));
        SimilarityTable<SongProfile> table = new SimilarityTable<>(List.of(song1), new EuclideanSimilarity());
        table.makeSimilarityTable();

        assertEquals(0.0, table.getRow(0).get(0));
    }

    @Test
    public void testSymmetricDistances() {
        SongProfile song1 = new SongProfile("Song A", List.of(1.0));
        SongProfile song2 = new SongProfile("Song B", List.of(3.0));
        SimilarityTable<SongProfile> table = new SimilarityTable<>(List.of(song1, song2), new EuclideanSimilarity());
        table.makeSimilarityTable();

        assertEquals(table.getRow(0).get(1), table.getRow(1).get(0));
    }

    @Test 
    public void testDistanceValue() {
        SongProfile song1 = new SongProfile("Song A", List.of(1.0));
        SongProfile song2 = new SongProfile("Song B", List.of(4.0));
        SimilarityTable<SongProfile> table = new SimilarityTable<>(List.of(song1, song2), new EuclideanSimilarity());
        table.makeSimilarityTable();
        
        assertEquals(3.0, table.getRow(0).get(1));
    }

    @Test public void testGetRowLength() {
        SongProfile song1 = new SongProfile("Song A", List.of(1.0));
        SongProfile song2 = new SongProfile("Song B", List.of(2.0));
        SimilarityTable<SongProfile> table = new SimilarityTable<>(List.of(song1, song2), new EuclideanSimilarity());
        table.makeSimilarityTable();

        assertEquals(2, table.getRow(0).size());
    }
}
