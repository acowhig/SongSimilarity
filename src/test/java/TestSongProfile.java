import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class TestSongProfile {
    @Test
    public void testSongProfileGetId() {
        SongProfile song = new SongProfile("SongA", List.of(1.0, 2.0));

        assertEquals("SongA", song.getId());
    }
    @Test
    public void testSongProfileSize() {
        SongProfile song = new SongProfile("SongA", List.of(1.0, 2.0));

        assertEquals(2, song.size());
    }
    @Test 
    public void testSongProfileGetValue() {
        SongProfile song = new SongProfile("SongA", List.of(1.0, 2.0));

        assertEquals(2.0, song.getValue(1));
    }

    @Test
    public void testSongProfileNaNValue() {
        SongProfile song = new SongProfile("Song A", List.of(1.0, Double.NaN));

        assertTrue(Double.isNaN(song.getValue(1)));
    }
}
