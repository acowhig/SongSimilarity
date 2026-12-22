import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class TestBuildPlaylist {
    @Test
    public void testSingleClusterRecommendations() {
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        Cluster cluster = new Cluster(new ArrayList<>());
        cluster.addSong(new SongProfile("Song A", List.of(1.0, 1.0)));
        cluster.addSong(new SongProfile("Song B", List.of(1.1, 1.1)));
        cluster.addSong(new SongProfile("Song C", List.of(1.2, 1.2)));
        List<Cluster> clusters = List.of(cluster);
        List<String> likedSongs = List.of("Song A");
        List<String> playlist = playlistBuilder.makePlaylist(clusters, likedSongs);

        assertEquals(2, playlist.size());
        assertTrue(playlist.contains("Song B"));
        assertTrue(playlist.contains("Song C"));
    }

    @Test
    public void testLikedSongsRemoved() {
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        Cluster cluster = new Cluster(new ArrayList<>());
        cluster.addSong(new SongProfile("Song A", List.of(1.0, 1.0)));
        cluster.addSong(new SongProfile("Song B", List.of(1.1, 1.1)));
        List<Cluster> clusters = List.of(cluster);
        List<String> likedSongs = List.of("Song A", "Song B");
        List<String> playlist = playlistBuilder.makePlaylist(clusters, likedSongs);

        assertTrue(playlist.isEmpty());
    }

    @Test
    public void testMultipleClusters() {
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        Cluster cluster1 = new Cluster(new ArrayList<>());
        Cluster cluster2 = new Cluster(new ArrayList<>());
        cluster1.addSong(new SongProfile("Song A", List.of(1.0, 1.0)));
        cluster1.addSong(new SongProfile("Song B", List.of(1.1, 1.1)));
        cluster2. addSong(new SongProfile("Song C", List.of(5.0, 5.0)));
        cluster2.addSong(new SongProfile("Song D", List.of(5.1, 5.1)));
        List<String> likedSongs = List.of("Song A", "Song C");
        List<String> playlist = playlistBuilder.makePlaylist(List.of(cluster1, cluster2), likedSongs);

        assertTrue(playlist.contains("Song B"));
        assertTrue(playlist.contains("Song D"));
    }

    @Test 
    public void testUnknownLikedSong() {
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        Cluster cluster = new Cluster(new ArrayList<>());
        cluster.addSong(new SongProfile("Song A", List.of(1.0)));
        List<String> playlist = playlistBuilder.makePlaylist(List.of(cluster), List.of("Missing Song"));
        assertTrue(playlist.isEmpty());
    }

    @Test 
    public void testMaximumPlaylistSize() {
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        Cluster cluster = new Cluster(new ArrayList<>());
        cluster.addSong(new SongProfile("Liked Song", List.of(1.0)));

        for (int i = 0; i <= 25; i++) {
            cluster.addSong(new SongProfile("Song" + i, List.of(1.0 + (i / 10))));
        }

        List<String> playlist = playlistBuilder.makePlaylist(List.of(cluster), List.of("Liked Song"));

        assertEquals(20, playlist.size());
    }
}
