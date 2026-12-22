import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) throws IOException{

        try {
            run(args);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return;
        }
    }

    private static void run(String[] args) throws IOException {
        argsLength(args);

        String flag = getFlag(args);

        List<Rating> ratings = CsvReader.readRatings(args[0]);

        if (flag == null) {
            runSong(ratings, args[1]);
            return;
        } 
        
        runCheck(args, flag, ratings);
    }

    private static void runCheck(String[] args, String flag, List<Rating> ratings) throws IOException {
        switch(flag) {
            case "-a" : runUser(ratings, args[1]);
            break;
            case "-u" : runSimilarity(ratings, args[1]);
            break;
            case "-p" : runPrediction(ratings, args[1]);
            break;
            case "-r" : runKMeansClustering(ratings, args[1], args);
            break;
            case "-s" : runMakePlaylist(ratings, args[1], args);
            break;
            default : throw new IOException("Unsupported argument");
        }
    }

    private static String getFlag(String[] args) throws IOException {
        String flag = args.length >= 3 ? args[2] : null;
        flagCheck(flag);
        if (!args[0].toLowerCase().endsWith(".csv")) {
            throw new IOException("invalid input file type");
        }
        if (!args[1].toLowerCase().endsWith(".csv")) {
            throw new IOException("invalid output file type");
        }
        return flag;
    }

    private static final Set<String> VALID_FLAGS = Set.of("-a", "-u", "-p", "-r", "-s");

    private static void flagCheck(String flag) throws IOException {
        if (flag != null && !VALID_FLAGS.contains(flag)) {
            throw new IOException("unsupported argument");
        }
    }

    private static void argsLength(String[] args) throws IOException {
        if (args.length < 2) {
            throw new IOException("too few arguments");
        }
        if (args.length > 3) {
            String flag = args[2];
            if (!"-r".equals(flag) && !"-s".equals(flag)) {
                throw new IOException("too many arguments");
            }
        }
    }

    private static void runSong(List<Rating> ratings, String output) throws IOException {
        Map<String, List<Integer>> ratingsBySong = new TreeMap<>();
        for (Rating r : ratings) {
            ratingsBySong.computeIfAbsent(r.getSong(), k -> new ArrayList<>()).add(r.getValue());
        }

        Map<String,SongSummary> summaries = new TreeMap<>();
        for (Map.Entry<String, List<Integer>> entry :ratingsBySong.entrySet()) {
            StatisticsCalculator calculator = new StatisticsCalculator();
            for (int rating : entry.getValue()) {
                calculator.addVariable(rating);
            }
            summaries.put(entry.getKey(), new SongSummary(
                entry.getValue().size(),
                calculator.getMean(),
                calculator.getStandardDeviation()));
        }

        CsvWriter.writeSongStatistics(output, summaries);
    }

    private static void runUser(List<Rating> ratings, String output) throws IOException {
        Map<String, Map<String, Integer>> ratingsByUser = new TreeMap<>();
        for (Rating r : ratings) {
            ratingsByUser.computeIfAbsent(r.getUser(), k -> new TreeMap<>()).put(r.getSong(), r.getValue());
        }

        UserFilter.removeUncooperativeUsers(ratingsByUser);

        Set<String> allSongs = new TreeSet<>();

        for (Map<String, Integer> songRatings : ratingsByUser.values()) {
            allSongs.addAll(songRatings.keySet());
        }

        CsvWriter.writeUserRatings(output, ratingsByUser, allSongs);
    }

    private static void runSimilarity(List<Rating> ratings, String output) throws IOException{
        Map<String, Map<String, Integer>> usersToRatings = loadCooperativeUsers(ratings);
        
        Map<String, Map<String, Double>> normalized = Normalizer.normalize(usersToRatings);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        List<SongProfile> songs = new ArrayList<>();
        for (String song : matrix.getSongs()) {
            songs.add(matrix.getSongProfile(song));
        }

        EuclideanSimilarity similarity = new EuclideanSimilarity();
        SimilarityTable<SongProfile> table = new SimilarityTable<>(songs, similarity);
        table.makeSimilarityTable();

        CsvWriter.writeSimilarityTable(output, table);
    }

    private static void runPrediction(List<Rating> ratings, String output) throws IOException {
        Map<String, Map<String, Integer>> usersToRatings = loadCooperativeUsers(ratings);

        Map<String, Map<String, Double>> normalized = Normalizer.normalize(usersToRatings);

        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        if (!matrix.hasMissingRatings()) {
            throw new IOException("no missing ratings");
        }

        List<UserProfile> users = new ArrayList<>();

        for(String user : matrix.getUsers()) {
            users.add(matrix.getUserProfile(user));
        }

        EuclideanSimilarity similarity = new EuclideanSimilarity();

        SimilarityTable<UserProfile> table = new SimilarityTable<>(users, similarity);

        table.makeSimilarityTable();

        RatingPrediction predictor = new RatingPrediction(matrix, table, usersToRatings);

        CsvWriter.writePredictions(output, predictor, matrix);
    }

    private static void runKMeansClustering(List<Rating> ratings, String output, String[] args) throws IOException {
        Map<String, Map<String, Integer>> usersToRatings = loadCooperativeUsers(ratings);
        List<String> selectedSongs = searchSelectedSongs(args);

        checkSelectedSongsExist(usersToRatings, selectedSongs);
        checkSongCount(usersToRatings, args);

        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> completedMatrix = completeMatrix(usersToRatings, filler);

        checkSelectedSongRatings(completedMatrix, selectedSongs);

        Map<String, Map<String, Double>> normalized = Normalizer.normalizeBySong(completedMatrix);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);

        List<SongProfile> songs = buildSongProfiles(matrix);

        KMeansClustering clustering = new KMeansClustering(songs);
        boolean recommendationExists = false;
        List<Cluster> clusters = clustering.cluster(selectedSongs);

        checkRecommendationsExist(selectedSongs, recommendationExists, clusters);

        CsvWriter.writeRecommendations(output, clusters, selectedSongs);
    }

    private static void runMakePlaylist(List<Rating> ratings, String output, String[] args) throws IOException {
        Map<String, Map<String, Integer>> usersToRatings = loadCooperativeUsers(ratings);

        if (args.length < 5) {
            throw new IOException("Not enough arguments to make a playlist");
        }

        int k;

        k = parseK(args);

        List<String> likedSongs = buildLikedSongs(args);

        if (likedSongs.size() < k) {
            throw new IOException("Number of songs not equal to k argument");
        }

        checkSelectedSongsExist(usersToRatings, likedSongs);
        FillMissingRatings filler = new FillMissingRatings();
        Map<String, Map<String, Double>> completedMatrix = completeMatrix(usersToRatings, filler);
        Map<String, Map<String, Double>> normalized = Normalizer.normalizeBySong(completedMatrix);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        List<SongProfile> songs = buildSongProfiles(matrix);
        List<String> centroidSongs = new ArrayList<>();

        for (int i = 0; i < k; i++) {
            centroidSongs.add(likedSongs.get(i));
        }

        KMeansClustering clustering = new KMeansClustering(songs);
        List<Cluster> clusters = clustering.cluster(centroidSongs);
        BuildPlaylist playlistBuilder = new BuildPlaylist();
        List<String> playlist = playlistBuilder.makePlaylist(clusters, likedSongs);
        
        CsvWriter.writePlaylist(output, playlist);
    }

    private static int parseK(String[] args) throws IOException {
        try {
            int k = Integer.parseInt(args[3]);
            if (k < 1) {
                throw new IOException("Must be a positive k value");
            }
            return k;
        } catch (NumberFormatException e) {
            throw new IOException("Invalid k value");
        }
    }

    private static List<String> buildLikedSongs(String[] args) throws IOException {
        List<String> likedSongs = new ArrayList<>();
        
        for (int i = 4; i < args.length; i++) {
            likedSongs.add(args[i]);
        }

        if (likedSongs.isEmpty()) {
            throw new IOException("Command line must contain liked songs");
        }

        Set<String> uniqueSongs = new TreeSet<>(likedSongs);

        if(uniqueSongs.size() != likedSongs.size()) {
            throw new IOException("duplicate song selections");
        }

        return likedSongs;
    }

    private static Map<String, Map<String, Double>> convertToDoubleMap(Map<String, Map<String, Integer>> usersToRatings) {
        Map<String, Map<String, Double>> result = new TreeMap<>();

        for (String user : usersToRatings.keySet()) {
            Map<String, Double> row = new TreeMap<>();

            for (String song : usersToRatings.get(user).keySet()) {
                row.put(song, usersToRatings.get(user).get(song).doubleValue());
            }
            result.put(user, row);
        }
        return result;
    }

    private static void checkSelectedSongRatings(Map<String, Map<String, Double>> completedMatrix, List<String> selectedSongs) throws IOException {
        for (String song : selectedSongs) {
            Set<Double> distinctRatings = new TreeSet<>();

            for (Map<String, Double> row : completedMatrix.values()) {
                Double rating = row.get(song);

                if (rating != null && !Double.isNaN(rating)) {
                    distinctRatings.add(rating);
                }
            }

            if (distinctRatings.size() < 2) {
                throw new IOException("selected songs must have more than one distinct rating");
            }
        }
    }

    private static void checkSelectedSongsExist(Map<String, Map<String, Integer>> usersToRatings, List<String> selectedSongs) throws IOException {
        Set<String> knownSongs = new TreeSet<>();

        for (Map<String, Integer> songRatings : usersToRatings.values()) {
            knownSongs.addAll(songRatings.keySet());
        }
        for (String song : selectedSongs) {
            if (!knownSongs.contains(song)) {
                throw new IOException("song input is unknown");
            }
        }
    }

    private static void checkSongCount(Map<String,Map<String,Integer>> usersToRatings, String[] args) throws IOException {
        Set<String> songs = new TreeSet<>();

        for (Map<String, Integer> songRatings : usersToRatings.values()) {
            songs.addAll(songRatings.keySet());
        }
        if (songs.size() <= args.length - 2) {
            throw new IOException("no songs to recommend. Songs may have been removed. Try with a larger file or fewer selections.");
        }
    }

    private static Map<String, Map<String, Double>> buildPredictedMatrix(Map<String, Map<String, Integer>> usersToRatings) {
        Map<String, Map<String, Double>> normalized = Normalizer.normalize(usersToRatings);
        RatingMatrix matrix = RatingMatrix.fromNormalized(normalized);
        List<UserProfile> users = new ArrayList<>();

        for (String user : matrix.getUsers()) {
            users.add(matrix.getUserProfile(user));
        }

        SimilarityTable<UserProfile> table = new SimilarityTable<>(users, new EuclideanSimilarity());
        table.makeSimilarityTable();
        RatingPrediction predictor = new RatingPrediction(matrix, table, usersToRatings);
        Map<String, Map<String, Double>> predicted = new TreeMap<>();

        for(String user : matrix.getUsers()) {
            Map<String, Double> row = new TreeMap<>();
            int userIndex = matrix.getUserIndex(user);

            for (String song : matrix.getSongs()) {
                int songIndex = matrix.getSongIndex(song);

                if(Double.isNaN(matrix.getRating(userIndex, songIndex))) {
                    row.put(song, predictor.predictRating(user, song));
                }
            }
            predicted.put(user, row);
        }
        return predicted;
    }

    private static List<SongProfile> buildSongProfiles(RatingMatrix matrix) {
        List<SongProfile> songs = new ArrayList<>();

        for (String song : matrix.getSongs()) {
            songs.add(matrix.getSongProfile(song));
        }
        return songs;
    }

    private static void checkRecommendationsExist(List<String> selectedSongs, boolean recommendationExists, List<Cluster> clusters)
            throws IOException {
        for (Cluster cluster : clusters) {
            for (SongProfile song : cluster.getSongs()) {
                if (!selectedSongs.contains(song.getId())) {
                    recommendationExists = true;
                }
            }
        }
        if (!recommendationExists) {
            throw new IOException("no recommendations");
        }
    }

    private static Map<String, Map<String, Double>> completeMatrix(Map<String, Map<String, Integer>> usersToRatings,
            FillMissingRatings filler) {
        Map<String, Map<String, Double>> originalMatrix = convertToDoubleMap(usersToRatings);
        Map<String, Map<String, Double>> predictedMatrix = buildPredictedMatrix(usersToRatings);
        Map<String, Map<String, Double>> completedMatrix = filler.fillMissingRatings(originalMatrix, predictedMatrix);
        return completedMatrix;
    }

    private static List<String> searchSelectedSongs(String[] args) throws IOException {
        List<String> selectedSongs = new ArrayList<>();

        for (int i = 3; i < args.length; i++) {
            selectedSongs.add(args[i]);
        }

        if (selectedSongs.isEmpty()) {
            throw new IOException("must select at lease one song for recommendations");
        }

        Set<String> uniqueSongs = new TreeSet<>(selectedSongs);

        if (uniqueSongs.size() != selectedSongs.size()) {
            throw new IOException("duplicate song selections");
        }
        return selectedSongs;
    }

    private static Map<String, Map<String, Integer>> loadCooperativeUsers(List<Rating> ratings) throws IOException {
        Map<String, Map<String, Integer>> usersToRatings = groupByUser(ratings);
        UserFilter.removeUncooperativeUsers(usersToRatings);

        if (usersToRatings.size() < 2) {
            throw new IOException("too few cooperative users");
        }
        return usersToRatings;
    }

    private static Map<String, Map<String, Integer>> groupByUser(List<Rating> ratings) {
        Map<String, Map<String,Integer>> usersToRatings = new TreeMap<>();
        for (Rating r : ratings) {
            usersToRatings.computeIfAbsent(r.getUser(), k -> new TreeMap<>()).put(r.getSong(), r.getValue());
        }
        return usersToRatings;
    }
}