import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

public class TestCsvReader {
    public void testFileNotFound() {
        assertThrows(IOException.class, () -> CsvReader.readRatings("fakefile.csv"));
    }
}
