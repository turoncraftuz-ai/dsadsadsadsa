package uz.bekauz.visual.hud;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * So'nggi 1 soniyadagi bosishlar sonini (CPS) hisoblovchi client-side yordamchi.
 */
public final class CpsTracker {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();

    private CpsTracker() {}

    public static void recordLeftClick() {
        LEFT_CLICKS.addLast(System.currentTimeMillis());
        prune();
    }

    public static int getCps() {
        prune();
        return LEFT_CLICKS.size();
    }

    private static void prune() {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!LEFT_CLICKS.isEmpty() && LEFT_CLICKS.peekFirst() < cutoff) {
            LEFT_CLICKS.pollFirst();
        }
    }
}
