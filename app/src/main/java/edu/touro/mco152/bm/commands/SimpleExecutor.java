package edu.touro.mco152.bm.commands;

public class SimpleExecutor {
    public boolean runCommand(BenchmarkCommand command) {
        return command.execute();
    }
}
