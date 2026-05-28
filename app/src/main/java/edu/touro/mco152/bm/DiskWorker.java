package edu.touro.mco152.bm;

import edu.touro.mco152.bm.commands.ReadCommand;
import edu.touro.mco152.bm.commands.SimpleExecutor;
import edu.touro.mco152.bm.commands.WriteCommand;

import edu.touro.mco152.bm.externalsys.SlackObserver;
import edu.touro.mco152.bm.persist.PersistObserver;
import edu.touro.mco152.bm.ui.UIHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static edu.touro.mco152.bm.App.*;

/**
 * Execute disk benchmarking as a Swing-compliant thread (only one of these threads can run at
 * once.) Cooperates with Swing to provide and make use of interim and final progress and
 * information, which is also recorded as needed to the persistence store, and log.
 * <p>
 * Depends on static values that describe the benchmark to be done having been set in App and Gui classes.
 * The DiskRun class is used to keep track of and persist info about each benchmark at a higher level (a run),
 * while the DiskMark class described each iteration's result, which is displayed by the UI as the benchmark run
 * progresses.
 * <p>
 * This class only knows how to do 'read' or 'write' disk benchmarks. It is instantiated by the
 * startBenchmark() method.
 * <p>
 * To be Swing compliant this class extends SwingWorker and declares that its final return (when
 * doInBackground() is finished) is of type Boolean, and declares that intermediate results are communicated to
 * Swing using an instance of the DiskMark class.
 */

public class DiskWorker implements Subject {

    // Record any success or failure status returned from SwingWorker (might be us or super)
    Boolean lastStatus = null;  // so far unknown

    // abstracted UIHandler for subscribing to DIP
    UIHandler uiHandler;

    SimpleExecutor executor = new SimpleExecutor();

    ArrayList<Observer> observers = new ArrayList<>();

    public DiskWorker(UIHandler uiHandler) {
        this.uiHandler = uiHandler;
        uiHandler.setupDynamicProgressBar();
        uiHandler.onProcess(this::onProcess);
        uiHandler.onDone(this::onDone);
    }

    protected Boolean execute() {

        /*
          We 'got here' because: 1: End-user clicked 'Start' on the benchmark UI,
          which triggered the start-benchmark event associated with the App::startBenchmark()
          method.  2: startBenchmark() then instantiated a DiskWorker, and called
          its (super class's) execute() method, causing Swing to eventually
          call this doInBackground() method.
         */
        Logger.getLogger(App.class.getName()).log(Level.INFO, "*** New worker thread started ***");
        log("Running readTest " + App.readTest + "   writeTest " + App.writeTest);
        log("num files: " + App.numOfMarks + ", num blks: " + App.numOfBlocks
                + ", blk size (kb): " + App.blockSizeKb + ", blockSequence: " + App.blockSequence);

        uiHandler.updateLegend();  // init chart legend info

        if (App.autoReset) {
            App.resetTestData();
            uiHandler.resetTestData();
        }

        /*
          The GUI allows a Write, Read, or both types of BMs to be started. They are done serially.
         */
        if (App.writeTest) {
            WriteCommand wc = new WriteCommand(uiHandler, numOfBlocks, numOfMarks, blockSizeKb, blockSequence);
            wc.addObserver(new PersistObserver());
            wc.addObserver(new SlackObserver());
            boolean result = executor.runCommand(wc);
            if (!result) {return false;}
        }

        /*
          Most benchmarking systems will try to do some cleanup in between 2 benchmark operations to
          make it more 'fair'. For example a networking benchmark might close and re-open sockets,
          a memory benchmark might clear or invalidate the Op Systems TLB or other caches, etc.
         */

        // try renaming all files to clear catch
        if (App.readTest && App.writeTest && !uiHandler.isUICancelled()) {
            uiHandler.displayMessage("""
                        For valid READ measurements please clear the disk cache by
                        using the included RAMMap.exe or flushmem.exe utilities.
                        Removable drives can be disconnected and reconnected.
                        For system drives use the WRITE and READ operations\s
                        independantly by doing a cold reboot after the WRITE""", "Clear Disk Cache Now");
        }

        // Same as above, just for Read operations instead of Writes.
        if (App.readTest) {
            ReadCommand rc = new ReadCommand(uiHandler, numOfBlocks, numOfMarks, blockSizeKb, blockSequence);
            rc.addObserver(new PersistObserver());
            rc.addObserver(new SlackObserver());
            boolean result = executor.runCommand(rc);
            if (!result) {return false;}
        }
        App.nextMarkNumber += App.numOfMarks;
        return true;
    }

    /**
     * Process a list of 'chunks' that have been processed, ie that our thread has previously
     * published to Swing. For my info, watch Professor Cohen's video -
     * Module_6_RefactorBadBM Swing_DiskWorker_Tutorial.mp4
     * @param markList a list of DiskMark objects reflecting some completed benchmarks
     */
    protected void onProcess(List<DiskMark> markList) {
        markList.stream().forEach((dm) -> {
            if (dm.type == DiskMark.MarkType.WRITE) {
                uiHandler.addWriteMark(dm);
            } else {
                uiHandler.addReadMark(dm);
            }
        });
    }

    protected void onDone() {
        // Obtain final status, might from doInBackground ret value, or SwingWorker error
        try {
            lastStatus = uiHandler.getResult();   // record for future access
        } catch (Exception e) {
            Logger.getLogger(App.class.getName()).warning("Problem obtaining final status: " + e.getMessage());
        }

        if (App.autoRemoveData) {
            Util.deleteDirectory(dataDir);
        }
        App.state = App.State.IDLE_STATE;
        uiHandler.adjustSensitivity();
    }

    public Boolean getLastStatus() {
        return lastStatus;
    }

    public void cancel() {
        uiHandler.cancel();
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(DiskMark dm) {
        for (Observer observer: observers){
            observer.update(dm);
        }
    }
}
