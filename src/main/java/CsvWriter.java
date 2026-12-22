import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

public class CsvWriter {
    public static void writeSongStatistics(
        String output,
        Map<String, SongSummary> summaries
    ) throws IOException {
        CSVFormat outputFormat = CSVFormat.DEFAULT.builder()
            .setHeader("song","number of ratings","mean","standard deviation")
            .build();

        try (Writer writer = new FileWriter(output);
            CSVPrinter printer = new CSVPrinter(writer, outputFormat)) {
                
            for (Map.Entry<String, SongSummary> entry : summaries.entrySet()) {
                SongSummary s = entry.getValue();
                printer.printRecord(
                    entry.getKey(),
                    s.getCount(),
                    s.getMean(),
                    s.getStandardDeviation());
            }
        } catch (FileNotFoundException e) {
            throw new IOException("Error: File output was not found");
        }
    }

    public static void writeUserRatings(
        String output,
        Map<String, Map<String,Integer>> ratingsByUser,
        Set<String> allSongs)
        throws IOException {
            
            CSVFormat outputFormat = CSVFormat.DEFAULT.builder()
                .setHeader("username", "song", "rating")
                .build();

            try (Writer writer = new FileWriter(output);
                CSVPrinter printer = new CSVPrinter(writer, outputFormat)) {

                    for (Map.Entry<String, Map<String, Integer>> userEntry : ratingsByUser.entrySet()) {
                        for (String song : allSongs) {
                            Integer rating = userEntry.getValue().get(song);
                            printer.printRecord(
                                userEntry.getKey(),
                                song,
                                rating != null ? rating : Double.NaN);
                        }
                    }
                } catch (FileNotFoundException e) {
                    throw new IOException("File output was not found");
                }
        }

    public static void writeSimilarityTable(String output, SimilarityTable<SongProfile> table) throws IOException{
        List<SongProfile> songs = table.getItems();

        CSVFormat outputFormat = CSVFormat.DEFAULT.builder()
            .setHeader("name1","name2","similarity")
            .build();

        try (Writer writer = new FileWriter(output);
            CSVPrinter printer = new CSVPrinter(writer, outputFormat)) {

            for (int i = 0; i < songs.size(); i++) {
                for (int j = i + 1; j < songs.size(); j++) {
                    printer.printRecord(songs.get(i).getId(), songs.get(j).getId(), table.getRow(i).get(j));
                }
            }
        } catch (FileNotFoundException e) {
            throw new IOException("Error: Output file not found");
        }
    }

    public static void writePredictions(String output, RatingPrediction predictor, RatingMatrix matrix) throws IOException {
        CSVFormat outputFormat = CSVFormat.DEFAULT.builder()
            .setHeader("song","user","predicted rating")
            .build();

        try (Writer writer = new FileWriter(output);
            CSVPrinter printer = new CSVPrinter(writer, outputFormat)) {

            for (String song : matrix.getSongs()) {
                for (String user : matrix.getUsers()) {
                    if (isMissing(matrix, user, song)) {
                        printer.printRecord(song, user, formatPrediction(predictor.predictRating(user, song)));
                    }
                }
            }
        } catch (FileNotFoundException e) {
            throw new IOException("Error: Output file not found");
        }
    }

    private static boolean isMissing(RatingMatrix matrix, String user, String song) {
        return Double.isNaN(matrix.getRating(matrix.getUserIndex(user), matrix.getSongIndex(song)));
    }

    private static String formatPrediction(double predicted) {
        return Double.isNaN(predicted) ? "NaN" : String.valueOf((int) predicted);
    }

    public static void writeRecommendations(String output, List<Cluster> clusters, List<String> selectedSongs) throws IOException {
        CSVFormat outputFormat = CSVFormat.DEFAULT.builder()
            .setHeader("user choice", "recommendation")
            .build();

        try (Writer writer = new FileWriter(output);
            CSVPrinter printer = new CSVPrinter(writer, outputFormat)) {
                List<String> sortedSelections = new ArrayList<>(selectedSongs);
                Collections.sort(sortedSelections);

                for (String selectedSong : sortedSelections) {
                    Cluster cluster = findCluster(clusters, selectedSong);
                    if (cluster != null) {
                        writeClusterRecommendations(printer, cluster, selectedSong, selectedSongs);
                    }
                }
        } catch (FileNotFoundException e) {
            throw new IOException("Error: Output file not found");
        }
    }

    public static void writePlaylist(String output, List<String> playlist) throws IOException {
        try (Writer writer = new FileWriter(output);
            CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
                for (String song : playlist) {
                    printer.printRecord(song);
                }
        } catch (FileNotFoundException e) {
            throw new IOException("Error: Output file not found");
        }
    }

    private static Cluster findCluster(List<Cluster> clusters, String songId) {
        for (Cluster cluster : clusters) {
            if (clusterContains(cluster, songId)) {
                return cluster;
            }
        }
        return null;
    }

    private static boolean clusterContains(Cluster cluster, String songId) {
        for (SongProfile song : cluster.getSongs()) {
            if (song.getId().equals(songId)) {
                return true;
            }
        }
        return false;
    }

    private static void writeClusterRecommendations(CSVPrinter printer, Cluster cluster, String selectedSong, List<String> selectedSongs) throws IOException {
        for (SongProfile song : cluster.getSongs()) {
            if (!song.getId().equals(selectedSong) && !selectedSongs.contains(song.getId())) {
                printer.printRecord(selectedSong, song.getId());
            }
        }
    }
}

