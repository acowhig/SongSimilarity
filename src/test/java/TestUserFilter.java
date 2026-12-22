import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

public class TestUserFilter {
    @Test
    public void testRemoveUncooperativeUser() {
        Map<String, Map<String,Integer>> users = new TreeMap<>();

        Map<String,Integer> ratings = new TreeMap<>();
        ratings.put("SongA", 3);
        ratings.put("SongB", 3);

        users.put("Eddie", ratings);
        UserFilter.removeUncooperativeUsers(users);
        assertEquals(0, users.size());
    }
    @Test
    public void testKeepCooperativeUser() {
        Map<String, Map<String,Integer>> users = new TreeMap<>();

        Map<String,Integer> ratings = new TreeMap<>();
        ratings.put("SongA", 1);
        ratings.put("SongB", 5);

        users.put("Eddie", ratings);
        UserFilter.removeUncooperativeUsers(users);
        assertEquals(1, users.size());
    }
    @Test
    public void testMixedUsers() {
        Map<String, Map<String,Integer>> users = new TreeMap<>();

        Map<String, Integer> user1 = new TreeMap<>();
        user1.put("SongA", 1);
        user1.put("SongB", 1);

        Map<String, Integer> user2 = new TreeMap<>();
        user2.put("SongA", 2);
        user2.put("SongB", 5);

        users.put("Eddie", user1);
        users.put("Fred", user2);

        UserFilter.removeUncooperativeUsers(users);

        assertFalse(users.containsKey("Eddie"));
        assertTrue(users.containsKey("Fred"));
    }

    @Test 
    public void testExactlyTwoDistanceRatings() {
        Map<String, Map<String, Integer>> users = new TreeMap<>();
        Map<String, Integer> ratings = new TreeMap<>();
        ratings.put("Song A", 1);
        ratings.put("Song B", 1);
        ratings.put("Song C", 5);
        users.put("Bob", ratings);
        UserFilter.removeUncooperativeUsers(users);

        assertTrue(users.containsKey("Bob"));
    }

    @Test 
    public void testEmptyUserRatings() {
        Map<String, Map<String, Integer>> users = new TreeMap<>();
        users.put("Bob", new TreeMap<>());
        UserFilter.removeUncooperativeUsers(users);

        assertFalse(users.containsKey("Bob"));
    }
}
