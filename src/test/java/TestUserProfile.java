import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class TestUserProfile {
    @Test
    public void testUserProfileGetId() {
        UserProfile user = new UserProfile("Bob", List.of(1.0, 2.0));

        assertEquals("Bob", user.getId());
    }
    @Test
    public void testUserProfileSize() {
        UserProfile user = new UserProfile("Bob", List.of(1.0, 2.0));

        assertEquals(2, user.size());
    }
    @Test 
    public void testUserProfileGetValue() {
        UserProfile user = new UserProfile("Bob", List.of(1.0, 2.0));

        assertEquals(2.0, user.getValue(1));
    }

    @Test 
    public void testUserProfileNaNValue() {
        UserProfile user = new UserProfile("Bob", List.of(1.0, Double.NaN));
        
        assertTrue(Double.isNaN(user.getValue(1)));
    }
}
