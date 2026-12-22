import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BuildPlaylist {
    public List<String> makePlaylist(List<Cluster> clusters, List<String> likedSongs) {
        Map<String, Double> bestScores = new TreeMap<>();

        for (String likedSongName : likedSongs) {
            SongProfile likedSong = findSong(clusters, likedSongName);

            if (likedSong == null) {
                continue;
            }

            Cluster containingCluster = findCluster(clusters, likedSongName);

            if (containingCluster == null) {
                continue;
            }

            scoreCandidatesInCluster(bestScores, likedSongName, likedSong, containingCluster);
        }
        
        removeLikedSong(likedSongs, bestScores);

        List<Map.Entry<String, Double>> sorted = new ArrayList<>(bestScores.entrySet());
        sorted.sort((a,b) -> Double.compare(b.getValue(), a.getValue()));
        List<String> playlist = new ArrayList<>();
        int limit = Math.min(20, sorted.size());

        addSongsToPlaylist(sorted, playlist, limit);
        return playlist;
    }

    private void scoreCandidatesInCluster(Map<String, Double> bestScores, String likedSongName, SongProfile likedSong,
            Cluster containingCluster) {
        for (SongProfile candidate : containingCluster.getSongs()) {
            if (candidate.getId().equals(likedSongName)) {
                continue;
            }

            double distance = distance(likedSong, candidate);

            if(Double.isNaN(distance)) {
                continue;
            }

            double score = 1.0/distance;

            keepBestCandidate(bestScores, candidate, score);
        }
    }

    private void addSongsToPlaylist(List<Map.Entry<String, Double>> sorted, List<String> playlist, int limit) {
        for (int i = 0; i < limit; i++) {
            playlist.add(sorted.get(i).getKey());
        }
    }

    private void removeLikedSong(List<String> likedSongs, Map<String, Double> bestScores) {
        for(String likedSong : likedSongs) {
                bestScores.remove(likedSong);
        }
    }

    private void keepBestCandidate(Map<String, Double> bestScores, SongProfile candidate, double score) {
        if(!bestScores.containsKey(candidate.getId())) {
            bestScores.put(candidate.getId(), score);
        } else {
            double currentScore = bestScores.get(candidate.getId());
            bestScores.put(candidate.getId(), Math.max(currentScore, score));
        }
    }

    private SongProfile findSong(List<Cluster> clusters, String songName) {
        for (Cluster cluster : clusters) {
            for (SongProfile song : cluster.getSongs()) {
                if (song.getId().equals(songName)) {
                    return song;
                }
            }
        }
        return null;
    }

    private Cluster findCluster(List<Cluster> clusters, String songName) {
        for (Cluster cluster : clusters) {
            for (SongProfile song : cluster.getSongs()) {
                if (song.getId().equals(songName)) {
                    return cluster;
                }
            }
        }
        return null;
    }

    private double distance(SongProfile song1, SongProfile song2) {
        double total = 0;
        int sharedRatings = 0;

        for(int i = 0; i < song1.size(); i++) {
            double value1 = song1.getValue(i);
            double value2 = song2.getValue(i);

            if(!Double.isNaN(value1) && !Double.isNaN(value2)) {
                double difference = value1 - value2;
                total += difference * difference;
                sharedRatings++;
            }
        }

        if(sharedRatings == 0) {
            return Double.NaN;
        }
        return Math.sqrt(total);
    }
}
