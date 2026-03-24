package edu.touro.mco152.bm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class UtilTest {

    @TempDir
    Path tempDir;

    /**
     * Right-BICEP: RIGHT - Checks that the right result is produced.
     * deleteDirectory() should return true and the directory should
     * no longer exist after deletion of a populated directory.
     */
    @Test
    void deleteDirectory1() throws IOException {
        File dir = tempDir.resolve("testDir").toFile();
        dir.mkdir();
        new File(dir, "file1.txt").createNewFile();
        new File(dir, "file2.txt").createNewFile();
        new File(dir, "file3.txt").createNewFile();

        boolean result = Util.deleteDirectory(dir);

        assertTrue(result);
        assertFalse(dir.exists());
    }

    /**
     * Right-BICEP: BOUNDARY - Checks behavior at the boundary of input.
     * CORRECT: EXISTENCE - an empty directory is the minimum meaningful
     * case for deleteDirectory — it exists but contains nothing.
     */
    @Test
    void deleteDirectory2() throws IOException {
        File dir = tempDir.resolve("emptyDir").toFile();
        dir.mkdir();

        boolean result = Util.deleteDirectory(dir);

        assertTrue(result);
        assertFalse(dir.exists());
    }

    /**
     * Right-BICEP: BOUNDARY - Checks behavior at the range boundaries.
     * CORRECT: RANGE - randInt() should always return a value within
     * [min, max] inclusive, never outside that range.
     * CORRECT: ORDER - "min <= result <= max" must always hold true.
     */
    @Test
    void randInt1() {
        int min = 1, max = 100;
        for (int i = 0; i < 10000; i++) {
            int result = Util.randInt(min, max);
            assertTrue(result >= min && result <= max,
                    "Result " + result + " outside range [" + min + ", " + max + "]");
        }
    }

    /**
     * Right-BICEP: BOUNDARY - Checks the degenerate boundary case.
     * CORRECT: CARDINALITY - when min == max, there is exactly one
     * possible value. randInt() must return that exact value every time.
     */
    @Test
    void randInt2() {
        for (int i = 0; i < 100; i++) {
            assertEquals(5, Util.randInt(5, 5));
        }
    }

    /**
     * Right-BICEP: RIGHT - Checks that the right result is produced.
     * randInt() should return random (usually different) numbers, not the same number each time.
     */
    @Test
    void randInt3() {
        int first = Util.randInt(0, 100);
        ArrayList<Integer> results = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            results.add(Util.randInt(0, 100));
        }
        assertAll(() -> assertNotEquals(first, results.get(0)));
    }
}