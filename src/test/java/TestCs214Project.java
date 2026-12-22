import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

public class TestCs214Project {
    private Path createTestCsv() throws IOException {
        Path input = Files.createTempFile("ratings", ".csv");
        Files.write(input, List.of(
            "SongA,User1,1",
            "SongB,User1,5",
            "SongC,User1,3",
            "SongD,User1,2",

            "SongA,User2,5",
            "SongB,User2,1",
            "SongC,User2,4",
            "SongD,User2,3",

            "SongA,User3,2",
            "SongB,User3,4",
            "SongD,User3,5"
        ));
        return input;
    }
    @Test 
    public void testTooFewArguments() {
        String[] args = {};

        assertDoesNotThrow(() -> Cs214Project.main(args));
    }

    @Test 
    public void testInvalidFlag() {
        String[] args = {"input.csv", "output.csv", "-x"};

        assertDoesNotThrow(() -> Cs214Project.main(args));
    }

    @Test 
    public void testPlaylistInvalidK() {
        String[] args = {"input.csv", "output.csv", "-s", "abc", "Song"};

        assertDoesNotThrow(() -> Cs214Project.main(args));
    }

    @Test 
    public void testInvalidInputFileType() {
        String[] args = {"input.txt", "output.csv"};

        assertDoesNotThrow(() -> Cs214Project.main(args));
    }

    @Test
    public void testRunSong() throws IOException{
        Path input = createTestCsv();
        Path output = Files.createTempFile("songs", ".csv");
        String[] args = {input.toString(), output.toString()};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }

    @Test 
    public void testRunUser() throws IOException {
        Path input = createTestCsv();
        Path output = Files.createTempFile("users", ".csv");
        String[] args = {input.toString(), output.toString(), "-a"};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }

    @Test 
    public void testRunSimilarity() throws Exception {
        Path input = createTestCsv();
        Path output = Files.createTempFile("similarity", ".csv");
        String[] args = {input.toString(), output.toString(), "-u"};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }

    @Test 
    public void testRunPrediction() throws Exception {
        Path input = createTestCsv();
        Path output = Files.createTempFile("prediction", ".csv");
        String[] args = {input.toString(), output.toString(), "-p"};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }

    @Test 
    public void testRunRecommendation() throws Exception {
        Path input = createTestCsv();
        Path output = Files.createTempFile("recommend", ".csv");
        String [] args = {input.toString(), output.toString(), "-r", "SongA", "SongB"};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }

    @Test 
    public void testRunPlaylist() throws Exception {
        Path input = createTestCsv();
        Path output = Files.createTempFile("playlist", ".csv");
        String [] args = {input.toString(), output.toString(), "-s", "1", "SongA"};
        Cs214Project.main(args);

        assertTrue(Files.size(output) > 0);
    }
}