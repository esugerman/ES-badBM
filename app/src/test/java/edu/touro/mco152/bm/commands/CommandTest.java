package edu.touro.mco152.bm.commands;

import edu.touro.mco152.bm.App;
import edu.touro.mco152.bm.persist.DiskRun;
import edu.touro.mco152.bm.ui.*;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandTest {

    /**
     * Bruteforce setup of static classes/fields to allow DiskWorker to run.
     *
     * @author lcmcohen
     */
    private static void setupDefaultAsPerProperties()
    {App.p = new Properties();

        // configure the embedded DB in .jDiskMark
        System.setProperty("derby.system.home", App.APP_CACHE_DIR);

        // may be null when tests not run in original proj dir, so use a default area
        if (App.locationDir == null) {
            App.locationDir = new File(System.getProperty("user.home"));
        }

        App.dataDir = new File(App.locationDir.getAbsolutePath()+File.separator+App.DATADIRNAME);

        if (App.dataDir.exists()) {
            if (App.dataDir.delete()) {
                System.out.println("removed existing data dir");
            } else {
                System.out.println("unable to remove existing data dir");
            }
        }
        else
        {
            App.dataDir.mkdirs(); // create data dir if not already present
        }
    }

    @Test
    public void testWriteCommand() {
        setupDefaultAsPerProperties();
        WriteCommand writeCommand = new WriteCommand(new ConsoleUIHandler(), 128, 25, 2048, DiskRun.BlockSequence.SEQUENTIAL);
        boolean result = writeCommand.execute();
        assertTrue(result);
    }

    @Test
    public void testReadCommand() {
        setupDefaultAsPerProperties();
        ReadCommand readCommand = new ReadCommand(new ConsoleUIHandler(), 128, 25, 2048, DiskRun.BlockSequence.SEQUENTIAL);
        boolean result = readCommand.execute();
        assertTrue(result);
    }
}