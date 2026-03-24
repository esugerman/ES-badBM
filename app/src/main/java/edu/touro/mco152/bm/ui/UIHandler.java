package edu.touro.mco152.bm.ui;

import edu.touro.mco152.bm.DiskMark;
import edu.touro.mco152.bm.persist.DiskRun;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public interface UIHandler {
    void init();
    void log(String message);

    void cancel();
    boolean isUICancelled();
    void setUIProgress(int percentComplete);
    void publishMark(DiskMark mark);
    Boolean getResult() throws ExecutionException, InterruptedException; // replaces get()

    void setBenchmarkTask(Callable<Boolean> task);
    void setupDynamicProgressBar();

    void onProcess(Consumer<List<DiskMark>> processMarkMethod);
    void onDone(Runnable doOnDone);

    void executeThread(); // replaces doInBackground()

    void updateLegend();
    void updateTitle(String diskInfo);

    void resetTestData();

    void addRun(DiskRun run);

    void displayMessage(String message, String title);
    void displayError(String message, String title);

    void addWriteMark(DiskMark dm);
    void addReadMark(DiskMark dm);

    void adjustSensitivity();
}
