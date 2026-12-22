import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class FillMissingRatings {
    public double weightedAverage(double songMean, double userMean, int numSongRatings, int numUserRatings) {
        return Math.round((songMean * numSongRatings + userMean * numUserRatings) / (numSongRatings + numUserRatings));
    }

    public Map<String, Map<String, Double>> fillMissingRatings(Map<String, Map<String,Double>> originalMatrix, Map<String, Map<String, Double>> predictedMatrix) {
        Map<String, Map<String, Double>> weightedMatrix = buildWeightedMatrix(originalMatrix);
        Map<String, Map<String, Double>> result = new TreeMap<>();

        for (String user : weightedMatrix.keySet()) {
            result.put(user, fillUserRow(originalMatrix.get(user), predictedMatrix.get(user), weightedMatrix.get(user)));
        }
        return result;
    }

    private Map<String, Double> fillUserRow(Map<String, Double> original, Map<String, Double> predicted, Map<String, Double> weighted) {
        Map<String, Double> row = new TreeMap<>();

        for (String song : weighted.keySet()) {
            Double predictedValue = predicted == null ? null : predicted.get(song);
            row.put(song, pickValue(original.get(song), predictedValue, weighted.get(song)));
        }
        return row;
    }

    private double pickValue(Double original, Double predicted, double weighted) {
        if (original != null) {
            return original;
        }
        if (predicted != null && !Double.isNaN(predicted)) {
            return predicted;
        }
        return weighted;
    }

    private Map<String, Map<String, Double>> buildWeightedMatrix(Map<String, Map<String, Double>> originalMatrix) {
        Map<String, Map<String, Double>> weighted = new TreeMap<>();
        TreeSet<String> allSongs = new TreeSet<>();
        
        for (Map<String, Double> ratings : originalMatrix.values()) {
            allSongs.addAll(ratings.keySet());
        }

        for (String user : originalMatrix.keySet()) {
            Map<String, Double> row = new TreeMap<>();

            for (String song : allSongs) {
                Double rating = originalMatrix.get(user).get(song);

                if (rating != null) {
                    row.put(song, rating);
                }
                else {
                    double songMean = getSongMean(originalMatrix, song);
                    double userMean = getUserMean(originalMatrix, user);
                    int numSongRatings = getNumSongRatings(originalMatrix, song);
                    int numUserRatings = getNumUserRatings(originalMatrix, user);

                    row.put(song, weightedAverage(songMean, userMean, numSongRatings, numUserRatings));
                }
            }
            weighted.put(user, row);
        }
        return weighted;
    }

    public double getSongMean(Map<String, Map<String, Double>> matrix, String song) {
        StatisticsCalculator calculator = new StatisticsCalculator();

        for (String user : matrix.keySet()) {
            Double rating = matrix.get(user).get(song);

            if (rating != null) {
                calculator.addVariable(rating);
            }
        }
        return calculator.getMean();
    }

    public double getUserMean(Map<String, Map<String, Double>> matrix, String user) {
        StatisticsCalculator calculator = new StatisticsCalculator();

        for (double rating : matrix.get(user).values()) {
            if (!Double.isNaN(rating)) {
                calculator.addVariable(rating);
            }
        }
        return calculator.getMean();
    }

    public int getNumSongRatings(Map<String, Map<String, Double>> matrix, String song) {
        int count = 0;

        for (String user : matrix.keySet()) {
            Double rating = matrix.get(user).get(song);

            if (rating != null) {
                count++;
            }
        }
        return count;
    }

    public int getNumUserRatings(Map<String, Map<String, Double>> matrix, String user) {
        int count = 0;

        for (Double rating : matrix.get(user).values()) {
            if (rating != null) {
                count++;
            }
        }
        return count;
    }
}
