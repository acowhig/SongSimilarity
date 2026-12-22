import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestStatisticsCalculator {
    private StatisticsCalculator statistics;
    @BeforeEach 
    public void resetValues() {
        statistics = new StatisticsCalculator();
    }
    @Test
    public void testMean() {
        statistics.addVariable(3);
        statistics.addVariable(5);
        statistics.addVariable(7);
        assertEquals(5.0, statistics.getMean());
    }
    @Test
    public void testMeanOfOne() {
        statistics.addVariable(5);
        assertEquals(5.0, statistics.getMean());
    }
    @Test
    public void testVariance() {
        statistics.addVariable(3);
        statistics.addVariable(5);
        statistics.addVariable(7);
        assertEquals(2.66667, statistics.getVariance(), 0.001);
    }
    @Test
    public void testSampleVariance() {
        statistics.addVariable(3);
        statistics.addVariable(5);
        statistics.addVariable(7);
        assertEquals(4.0, statistics.getSampleVariance());
    }
    @Test
    public void testStandardDeviation() {
        statistics.addVariable(3);
        statistics.addVariable(5);
        statistics.addVariable(7);
        assertEquals(Math.sqrt(2.66667), statistics.getStandardDeviation(), 0.001);
    }
    @Test
    public void testRemoveVariable() {
        statistics.addVariable(3);
        statistics.addVariable(5);
        statistics.addVariable(7);
        statistics.removeVariable(7);
        assertEquals(4.0, statistics.getMean());
    }
}
