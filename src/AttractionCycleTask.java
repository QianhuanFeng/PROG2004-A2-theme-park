/**
 * One runnable task per attraction, used to run several attractions at the same time (Part 8).
 *
 * <p>Each task runs a fixed number of cycles on its own attraction and adds every served seat to
 * the shared {@link VisitorTally}. The task is a {@link Runnable}, so many of them can be handed to
 * an {@code ExecutorService} instead of starting threads by hand: the pool decides which worker
 * thread runs which task.</p>
 *
 * <p>The short sleep between cycles is there only so the console shows the two attractions
 * genuinely interleaving; it also makes the thread-safety of the tally observable.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class AttractionCycleTask implements Runnable {

    /** The attraction this task operates. */
    private final Attraction attraction;

    /** How many cycles this task should attempt. */
    private final int cyclesToRun;

    /** Pause between two cycles, in milliseconds. */
    private final int pauseMillis;

    /**
     * Creates the task.
     *
     * @param attraction the attraction to run
     * @param cyclesToRun how many cycles to attempt
     * @param pauseMillis pause between cycles, in milliseconds
     */
    public AttractionCycleTask(Attraction attraction, int cyclesToRun, int pauseMillis) {
        if (attraction == null) {
            throw new IllegalArgumentException("A task needs an attraction.");
        }
        this.attraction = attraction;
        this.cyclesToRun = Math.max(0, cyclesToRun);
        this.pauseMillis = Math.max(0, pauseMillis);
    }

    /**
     * Runs the cycles, adding each cycle's served seats to the shared total.
     */
    @Override
    public void run() {
        System.out.println("[THREAD] " + Thread.currentThread().getName() + " started working on "
                + attraction.getKind() + " '" + attraction.getName() + "'.");
        for (int cycle = 0; cycle < cyclesToRun; cycle++) {
            // the attraction adds its own served seats to the attached park-wide tally
            attraction.runCycle();
            if (pauseMillis > 0) {
                try {
                    Thread.sleep(pauseMillis);
                } catch (InterruptedException exception) {
                    // keep the interrupt flag so the pool can shut the task down cleanly
                    Thread.currentThread().interrupt();
                    System.out.println("[THREAD] " + Thread.currentThread().getName()
                            + " was interrupted and stops early.");
                    return;
                }
            }
        }
        System.out.println("[THREAD] " + Thread.currentThread().getName() + " finished "
                + attraction.getKind() + " '" + attraction.getName() + "'.");
    }
}
