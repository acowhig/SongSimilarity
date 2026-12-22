import java.util.ArrayList;
import java.util.List;

public class Cluster {
    private List<Double> centroid;
    private final List<SongProfile> songs;

    public Cluster(List<Double> centroid) {
        this.centroid = centroid;
        this.songs = new ArrayList<>();
    }

    public List<Double> getCentroid() {
        return centroid;
    }

    public void setCentroid(List<Double> centroid) {
        this.centroid = centroid;
    }

    public List<SongProfile> getSongs() {
        return songs;
    }

    public void clearSongs() {
        songs.clear();
    }

    public void addSong(SongProfile song) {
        songs.add(song);
    }
}
