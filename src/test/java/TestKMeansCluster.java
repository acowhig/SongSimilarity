import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

public class TestKMeansCluster {
    @Test 
    public void testSingleCluster() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0, 1.0));
        SongProfile songB = new SongProfile("Song B", List.of(1.0, 1.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB));
        List<Cluster> clusters = clustering.cluster(List.of("Song A"));
        
        assertEquals(1, clusters.size());
        assertEquals(2, clusters.get(0).getSongs().size());
    }

    @Test 
    public void testUnknownCentroidSong() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA));

        assertThrows(IllegalArgumentException.class, () -> clustering.cluster(List.of("Missing Song")));
    }

    @Test 
    public void testClusterCountMatchesCentroids() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0));
        SongProfile songB = new SongProfile("Song B", List.of(5.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB));
        List<Cluster> clusters = clustering.cluster(List.of("Song A", "Song B"));

        assertEquals(2, clusters.size());
    }

    @Test 
    public void testSongsAssignedToClusters() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0));
        SongProfile songB = new SongProfile("Song B", List.of(1.1));
        SongProfile songC = new SongProfile("Song C", List.of(5.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB, songC));
        List<Cluster> clusters = clustering.cluster(List.of("Song A", "Song C"));
        
        int totalSongs = 0;

        for(Cluster cluster : clusters) {
            totalSongs += cluster.getSongs().size();
        }

        assertEquals(3, totalSongs);
    }

    @Test 
    public void testEverySongAppearsOnce() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0));
        SongProfile songB = new SongProfile("Song B", List.of(2.0));
        SongProfile songC = new SongProfile("Song C", List.of(3.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB, songC));
        List<Cluster> clusters = clustering.cluster(List.of("Song A", "Song C"));

        int appearances = 0;

        for (Cluster cluster : clusters) {
            for (SongProfile song : cluster.getSongs()) {
                if (song.getId().equals("Song B")) {
                    appearances++;
                }
            }
        }

        assertEquals(1, appearances);
    }

    @Test 
    public void testIdenticalSongsClusterTogether() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0, 2.0));
        SongProfile songB = new SongProfile("Song B", List.of(1.0, 2.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB));
        List<Cluster> clusters = clustering.cluster(List.of("Song A"));

        assertEquals(2, clusters.get(0).getSongs().size());
    }

    @Test 
    public void testclustersWithNaNRatings() {
        SongProfile songA = new SongProfile("Song A", List.of(1.0, Double.NaN));
        SongProfile songB = new SongProfile("Song B", List.of(1.1, Double.NaN));
        SongProfile songC = new SongProfile("Song C", List.of(5.0, Double.NaN));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB, songC));
        List<Cluster> clusters = clustering.cluster(List.of("Song A", "Song C"));

        int totalSongs = 0;

        for (Cluster cluster : clusters) {
            totalSongs += cluster.getSongs().size();
        }

        assertEquals(3, totalSongs);
    }
    @Test 
    public void testClusterAllNaNSong() {
        SongProfile songA = new SongProfile("Song A", List.of(Double.NaN, Double.NaN));
        SongProfile songB = new SongProfile("Song B", List.of(1.0, 2.0));
        KMeansClustering clustering = new KMeansClustering(List.of(songA, songB));
        List<Cluster> clusters = clustering.cluster(List.of("Song B"));

        assertEquals(1, clusters.size());
        assertEquals(2, clusters.get(0).getSongs().size());
    }
}