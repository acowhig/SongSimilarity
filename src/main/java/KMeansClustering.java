import java.util.ArrayList;
import java.util.List;

public class KMeansClustering {
    private final List<SongProfile> songs;
    private static final int ITERATIONS = 10;

    public KMeansClustering(List<SongProfile> songs) {
        this.songs = songs;
    }

    public List<Cluster> cluster(List<String> initialCentroidSongs) {
        List<Cluster> clusters = initializeClusters(initialCentroidSongs);

        for (int i = 0; i < ITERATIONS; i++) {
            clearClusters(clusters);
            assignSongsToClusters(clusters);
            recalculateCentroids(clusters);
        }
        return clusters;
    }

    private List<Cluster> initializeClusters(List<String> centroidSongs) {
        List<Cluster> clusters = new ArrayList<>();
        
        for (String songName : centroidSongs) {
            SongProfile song = findSong(songName);
            List<Double> centroid = new ArrayList<>();
            for (int i = 0; i < song.size(); i++) {
                centroid.add(song.getValue(i));
            }
            clusters.add(new Cluster(centroid));
        }
        return clusters;
    }

    private SongProfile findSong (String songName) {
        for (SongProfile song : songs) {
            if (song.getId().equals(songName)) {
                return song;
            }
        }
        throw new IllegalArgumentException("Error: Song " + songName + " is unknown");
    }

    private void clearClusters(List<Cluster> clusters) {
        for (Cluster cluster : clusters) {
            cluster.clearSongs();
        }
    }

    private void assignSongsToClusters(List<Cluster> clusters) {
        for (SongProfile song : songs) {
            int idealCluster = -1;
            double optimalDistance = Double.MAX_VALUE;

            for (int i = 0; i < clusters.size(); i++) {
                double distance = distanceToCentroid(song, clusters.get(i).getCentroid());
                
                if (distance < optimalDistance) {
                    optimalDistance = distance;
                    idealCluster = i;
                }
            }
            clusters.get(idealCluster).addSong(song);
        }
    }

    private double distanceToCentroid(SongProfile song, List<Double> centroid) {
        double total = 0;

        for (int i = 0; i < song.size(); i++) {
            double rating = song.getValue(i);
            double center = centroid.get(i);

            if (!Double.isNaN(rating) && !Double.isNaN(center)) {
                double difference = rating - center;
                total += difference * difference;
            }
        }
        return Math.sqrt(total);
    }

    private void recalculateCentroids(List<Cluster> clusters) {
        for (Cluster cluster : clusters) {
            if (cluster.getSongs().isEmpty()) {
                continue;
            }

            int songListLength = cluster.getSongs().get(0).size();
            List<Double> centroid = new ArrayList<>();

            resetCentroid(cluster, songListLength, centroid);
        }
    }

    private void resetCentroid(Cluster cluster, int songListLength, List<Double> centroid) {
        for (int i = 0; i < songListLength; i++) {
            double total = 0;
            int count = 0;

            for (SongProfile song : cluster.getSongs()) {
                double rating = song.getValue(i);

                if (!Double.isNaN(rating)) {
                    total += rating;
                    count++;
                }
            }
            centroid.add(count == 0 ? Double.NaN : total / count);
        }
        cluster.setCentroid(centroid);
    }
}