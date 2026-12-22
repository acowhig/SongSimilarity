import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TestRating {
    @Test
    public void testGetSong() {
        Rating r = new Rating("SongA", "Eddie", 4);
        assertEquals("SongA", r.getSong());
    }
    @Test
    public void testGetUser() {
        Rating r = new Rating("SongA", "Eddie", 4);
        assertEquals("Eddie", r.getUser());
    }
    @Test
    public void testGetValue() {
        Rating r = new Rating("SongA", "Eddie", 4);
        assertEquals(4, r.getValue());
    }
}
