import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestSongSimilarity {
    @Test
    public void testGetCount() {
        SongSummary s = new SongSummary(12, 5.7, 1.3);
        assertEquals(12, s.getCount());
    }
    @Test
    public void testGetMean() {
        SongSummary s = new SongSummary(12, 5.7, 1.3);
        assertEquals(5.7, s.getMean());
    }
    @Test
    public void testGetStandardDeviation() {
        SongSummary s = new SongSummary(12, 5.7, 1.3);
        assertEquals(1.3, s.getStandardDeviation());
    }
}
