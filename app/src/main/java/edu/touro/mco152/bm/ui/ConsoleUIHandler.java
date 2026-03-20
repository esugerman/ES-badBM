package edu.touro.mco152.bm.ui;

import edu.touro.mco152.bm.App;
import edu.touro.mco152.bm.DiskMark;
import edu.touro.mco152.bm.UIHandler;
import edu.touro.mco152.bm.persist.DiskRun;

import java.io.File;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class ConsoleUIHandler implements UIHandler {

    private Callable<Boolean> benchmarkTask;
    private Consumer<List<DiskMark>> processMarkMethod;
    private Runnable doOnDone;
    private volatile boolean cancelled = false;
    private Boolean result = null;
    private Scanner sc = new Scanner(System.in);

    /**
     * Bruteforce setup of static classes/fields to allow DiskWorker to run.
     *
     * @author lcmcohen
     */
    @Override
    public void init()
    {
        /// Do the minimum of what  App.init() would do to allow to run.
        Gui.mainFrame = new MainFrame();
        App.p = new Properties();
        App.loadConfig();

        Gui.progressBar = Gui.mainFrame.getProgressBar(); //must be set or get Nullptr

        // configure the embedded DB in .jDiskMark
        System.setProperty("derby.system.home", App.APP_CACHE_DIR);

        // code from startBenchmark
        //4. create data dir reference

        // may be null when tests not run in original proj dir, so use a default area
        if (App.locationDir == null) {
            App.locationDir = new File(System.getProperty("user.home"));
        }

        App.dataDir = new File(App.locationDir.getAbsolutePath()+File.separator+App.DATADIRNAME);

        //5. remove existing test data if exist
        if (App.dataDir.exists()) {
            if (App.dataDir.delete()) {
                App.log("removed existing data dir");
            } else {
                App.log("unable to remove existing data dir");
            }
        }
        else
        {
            App.dataDir.mkdirs(); // create data dir if not already present
        }
    }

    @Override
    public void log(String message) {
        System.out.println(message);
    }

    @Override
    public void executeThread() {
        new Thread(() -> {
            try {
                result = benchmarkTask.call();
            } catch (Exception e) {
                result = false;
            } finally {
                if (doOnDone != null) doOnDone.run();
                System.exit(0);
            }
        }).start();
    }

    @Override public void setBenchmarkTask(Callable<Boolean> task) { this.benchmarkTask = task; }
    @Override public void cancel() { cancelled = true; }
    @Override public boolean isUICancelled() { return cancelled; }

    @Override
    public void setUIProgress(int percentComplete) {
        System.out.print("\rProgress: " + percentComplete + "%");
    }

    @Override
    public void publishMark(DiskMark mark) {
        // no batching needed — call directly
        if (processMarkMethod != null)
            processMarkMethod.accept(List.of(mark));
    }

    @Override public Boolean getResult() { return result; }
    @Override public void onProcess(Consumer<List<DiskMark>> handler) { this.processMarkMethod = handler; }
    @Override public void onDone(Runnable handler) { this.doOnDone = handler; }

    @Override public void displayMessage(String message, String title) {
        System.out.println("\n[" + title + "] " + message);
        System.out.println("\nPress ENTER to continue...");
        sc.nextLine(); // wait for ENTER to confirm user read message.
    }
    @Override public void displayError(String message, String title) {
        System.out.println("\n[ERROR - " + title + "] " + message);
        System.out.println("\nPress ENTER to continue...");
        sc.nextLine(); // wait for ENTER to confirm user read message.
    }
    @Override public void updateTitle(String diskInfo) { System.out.println("Disk: " + diskInfo); }
    @Override public void addWriteMark(DiskMark dm) { System.out.println("Write: " + dm.getBwMbSec() + " MB/s"); }
    @Override public void addReadMark(DiskMark dm) { System.out.println("Read: " + dm.getBwMbSec() + " MB/s"); }

    // no-ops — nothing to reset or adjust in console
    @Override public void setupDynamicProgressBar() {}
    @Override public void updateLegend() {}
    @Override public void resetTestData() {}
    @Override public void addRun(DiskRun run) {}
    @Override public void adjustSensitivity() {}
}