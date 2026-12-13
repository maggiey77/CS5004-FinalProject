package model;

/** Counts first-attempt misses on distinct questions. Never increases difficulty. */
// OOD: Single responsibility principle - manages difficulty adjustment only.
public final class DifficultyManager {
    // OOD: Encapsulation - protects the internal difficulty state.
    private Level level;
    private int consecutiveWrong;
    public DifficultyManager(Level initial) { this(initial, 0); }
    DifficultyManager(Level level, int consecutiveWrong) {
        this.level = level;
        this.consecutiveWrong = consecutiveWrong;
    }
    public Level level() { return level; }
    public int consecutiveWrong() { return consecutiveWrong; }

    /** Returns true when a new, lower level was selected. */
    public boolean recordFirstAttempt(boolean correct) {
        if (correct) { consecutiveWrong = 0; return false; }
        if (++consecutiveWrong < 3) return false;
        consecutiveWrong = 0;
        Level lower = level.lower();
        boolean changed = lower != level;
        level = lower;
        return changed;
    }
}
