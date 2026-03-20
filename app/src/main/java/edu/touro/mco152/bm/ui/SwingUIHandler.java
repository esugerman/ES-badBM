package edu.touro.mco152.bm.ui;

import edu.touro.mco152.bm.App;
import edu.touro.mco152.bm.DiskMark;
import edu.touro.mco152.bm.UIHandler;
import edu.touro.mco152.bm.persist.DiskRun;
import org.eclipse.persistence.queries.Call;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class SwingUIHandler extends SwingWorker<Boolean, DiskMark> implements UIHandler {

    Callable<Boolean> benchmarkTask;

    /**
     * Initialize the GUI Application.
     */
    @Override
    public void init() {
        Gui.mainFrame = new MainFrame();
        Gui.selFrame = new SelectFrame();
        App.p = new Properties();
        App.loadConfig();
        System.out.println(App.getConfigString());
        Gui.mainFrame.refreshConfig();
        Gui.mainFrame.setLocationRelativeTo(null);
        Gui.progressBar = Gui.mainFrame.getProgressBar();

        // configure the embedded DB in .jDiskMark
        System.setProperty("derby.system.home", App.APP_CACHE_DIR);
        App.loadSavedRuns();

        Gui.mainFrame.setVisible(true);

        // save configuration on exit...
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                App.saveConfig();
            }
        });
    }

    @Override
    public void log(String message) {
        Gui.mainFrame.msg(message);
    }

    @Override
    public void cancel() {
        cancel(true);
    }

    @Override
    public boolean isUICancelled() {
        return isCancelled();
    }

    @Override
    protected Boolean doInBackground() throws Exception {
        return benchmarkTask.call();
    }

    @Override
    public void setUIProgress(int percentComplete) {
        setProgress(percentComplete);
    }

    @Override
    public void publishMark(DiskMark mark) {
        publish(mark);
    }

    @Override
    public Boolean getResult() throws ExecutionException, InterruptedException {
        return get();
    }

    @Override
    public void setBenchmarkTask(Callable<Boolean> task) {
        this.benchmarkTask = task;
    }

    @Override
    public void setupDynamicProgressBar() {
        addPropertyChangeListener((final PropertyChangeEvent event) -> {
            switch (event.getPropertyName()) {
                case "progress":
                    int value = (Integer) event.getNewValue();
                    Gui.progressBar.setValue(value);
                    long kbProcessed = (value) * App.targetTxSizeKb() / 100;
                    Gui.progressBar.setString(kbProcessed + " / " + App.targetTxSizeKb());
                    break;
                case "state":
                    switch ((SwingWorker.StateValue) event.getNewValue()) {
                        case STARTED:
                            Gui.progressBar.setString("0 / " + App.targetTxSizeKb());
                            break;
                        case DONE:
                            break;
                    } // end inner switch
                    break;
            }
        });
    }

    Consumer<List<DiskMark>> processMarkMethod;
    @Override
    public void onProcess(Consumer<List<DiskMark>> processMarkMethod) {
        this.processMarkMethod = processMarkMethod;
    }

    @Override
    public void process(List<DiskMark> diskMarks) {
        processMarkMethod.accept(diskMarks);
    }

    Runnable doOnDone;
    @Override
    public void onDone(Runnable doOnDone) {
        this.doOnDone = doOnDone;
    }

    @Override
    public void done() {
        doOnDone.run();
    }

    @Override
    public void executeThread() {
        execute();
    }

    @Override
    public void updateLegend() {
        Gui.updateLegend();
    }

    @Override
    public void resetTestData() {
        Gui.resetTestData();
    }

    @Override
    public void updateTitle(String diskInfo) {
        Gui.chartPanel.getChart().getTitle().setVisible(true);
        Gui.chartPanel.getChart().getTitle().setText(diskInfo);
    }

    @Override
    public void addRun(DiskRun run) {
        Gui.runPanel.addRun(run);
    }

    @Override
    public void displayMessage(String message, String title) {
        JOptionPane.showMessageDialog(Gui.mainFrame, message, title, JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    public void displayError(String message, String title) {
        JOptionPane.showMessageDialog(Gui.mainFrame, message, title, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void addWriteMark(DiskMark dm) {
        Gui.addWriteMark(dm);
    }

    @Override
    public void addReadMark(DiskMark dm) {
        Gui.addReadMark(dm);
    }

    @Override
    public void adjustSensitivity() {
        Gui.mainFrame.adjustSensitivity();
    }
}
