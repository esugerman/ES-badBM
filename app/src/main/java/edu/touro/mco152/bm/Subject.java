package edu.touro.mco152.bm;

import edu.touro.mco152.bm.persist.DiskRun;

public interface Subject {
    void addObserver(Observer observer);

    void removeObserver(Observer observer);

    void notifyObservers(DiskMark dm);
    }
