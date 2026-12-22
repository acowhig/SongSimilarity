import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class TestCluster {
    @Test
    public void testConstructor() {
        List<Double> centroid = List.of(1.0, 2.0, 3.0);
        Cluster cluster = new Cluster(centroid);

        assertEquals(centroid, cluster.getCentroid());
        assertTrue(cluster.getSongs().isEmpty());
    }

    @Test
    public void testSetCentroid() {
        Cluster cluster = new Cluster(new ArrayList<>());
        List<Double> newCentroid = List.of(4.0, 5.0, 6.0);
        cluster.setCentroid(newCentroid);

        assertEquals(newCentroid, cluster.getCentroid());
    }

    @Test
    public void testAddSong() {
        Cluster cluster = new Cluster(new ArrayList<>());
        SongProfile song = new SongProfile("Song A", List.of(1.0, 2.0));
        cluster.addSong(song);

        assertEquals(1, cluster.getSongs().size());
        assertTrue(cluster.getSongs().contains(song));
    }

    @Test
    public void testGetSongs() {
        Cluster cluster = new Cluster(new ArrayList<>());
        SongProfile song1 = new SongProfile("Song A", List.of(1.0));
        SongProfile song2 = new SongProfile("Song B", List.of(2.0));
        cluster.addSong(song1);
        cluster.addSong(song2);
        List<SongProfile> songs = cluster.getSongs();

        assertEquals(2, songs.size());
        assertEquals(song1, songs.get(0));
        assertEquals(song2, songs.get(1));
    }

    @Test
    public void testClearSongs() {
        Cluster cluster = new Cluster(new ArrayList<>());
        cluster.addSong(new SongProfile("Song A", List.of(1.0)));
        cluster.addSong(new SongProfile("Song B", List.of(2.0)));
        cluster.clearSongs();

        assertTrue(cluster.getSongs().isEmpty());
    }
}
