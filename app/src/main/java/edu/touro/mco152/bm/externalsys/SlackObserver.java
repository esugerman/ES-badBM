package edu.touro.mco152.bm.externalsys;

import edu.touro.mco152.bm.DiskMark;
import edu.touro.mco152.bm.Observer;

public class SlackObserver implements Observer {

    private static final double THRESHOLD_PERCENT = 3.0;
    private final SlackManager slackManager;

    public SlackObserver() {
        this.slackManager = new SlackManager("BadBM");
    }

    @Override
    public void update(DiskMark mark) {

        double avg = mark.getCumAvg();
        double max = mark.getCumMax();
        double threshold = avg * (1 + THRESHOLD_PERCENT / 100.0);

        if (max > threshold) {
            String msg = String.format(
                    ":warning: Read benchmark mark #%d — max time *%.2f ms* exceeds 3%% above average *%.2f ms*.",
                    mark.getMarkNum(), max, avg
            );
            slackManager.postMsg2OurChannel(msg);
        }
    }
}