package edu.touro.mco152.bm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @BeforeEach
    void resetAppState() {
        App.wMax = -1;
        App.wMin = -1;
        App.wAvg = -1;
        App.rMax = -1;
        App.rMin = -1;
        App.rAvg = -1;
        App.nextMarkNumber = 1;
        App.blockSizeKb = 512;
        App.numOfBlocks = 32;
        App.numOfMarks = 25;
    }

    /**
     * Right-BICEP: RIGHT - Checks that the right result is produced.
     * updateMetrics() should correctly set wMax, wMin, and wAvg on the
     * first WRITE mark when all metrics start at -1.
     */
    @Test
    void updateMetrics1() {
        DiskMark mark = new DiskMark(DiskMark.MarkType.WRITE);
        mark.setMarkNum(1);
        mark.setBwMbSec(100.0);

        App.updateMetrics(mark);

        assertEquals(100.0, App.wMax);
        assertEquals(100.0, App.wMin);
        assertEquals(100.0, App.wAvg);
    }

    /**
     * Right-BICEP: BOUNDARY - Checks behavior at the boundary of valid input range.
     * CORRECT: RANGE - zero is the minimum meaningful throughput value.
     * updateMetrics() should handle zero throughput without crashing,
     * and correctly set all metrics to zero.
     */
    @Test
    void updateMetrics2() {
        DiskMark mark = new DiskMark(DiskMark.MarkType.WRITE);
        mark.setMarkNum(1);
        mark.setBwMbSec(0.0);

        App.updateMetrics(mark);

        assertEquals(0.0, App.wMax);
        assertEquals(0.0, App.wMin);
        assertEquals(0.0, App.wAvg);
    }

    /**
     * Right-BICEP: ERROR CONDITIONS - Checks that the method handles
     * bad input gracefully. Passing null should throw NullPointerException
     * since the method accesses mark.type immediately.
     * CORRECT: EXISTENCE - tests behavior when the object does not exist (null).
     */
    @Test
    void updateMetrics3() {
        assertThrows(NullPointerException.class, () -> App.updateMetrics(null));
    }

    /**
     * Right-BICEP: BOUNDARY via @ParameterizedTest - Checks multiple input
     * combinations at the boundary of the calculation.
     * CORRECT: CARDINALITY - tests with 0 marks, 1 mark, and many marks
     * to verify the multiplication scales correctly.
     */
    @ParameterizedTest
    @CsvSource({
            "512, 32, 25, 409600",   // normal case
            "512, 32, 1,  16384",    // single mark — cardinality boundary
            "512, 32, 0,  0",        // zero marks — cardinality boundary
            "1,   1,  1,  1"         // minimum possible values
    }) void targetTxSizeKb1(int blockSizeKb, int numOfBlocks, int numOfMarks, long expected) {
        App.blockSizeKb = blockSizeKb;
        App.numOfBlocks = numOfBlocks;
        App.numOfMarks = numOfMarks;

        assertEquals(expected, App.targetTxSizeKb());
    }

    /**
     * Right-BICEP: PERFORMANCE - targetTxSizeKb() is a simple multiplication
     * and should complete well under 100ms even when called many times.
     */
    @Test
    void targetTxSizeKb2() {
        long start = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            App.targetTxSizeKb();
        }
        long elapsed = System.currentTimeMillis() - start;
        assertTrue(elapsed < 100, "100k calls took " + elapsed + "ms, expected < 100ms");
    }
}