import model.GameStats;

public class GameStatsTest {
    public static void main(String[] args) {
        int failed = 0;

        failed += testResetSetsZeroMoves() ? 0 : 1;
        failed += testIncrementMovesIncreasesCounter() ? 0 : 1;
        failed += testEndGameStopsTimer() ? 0 : 1;
        failed += testFormattedTimeHasColon() ? 0 : 1;

        System.out.println("GameStatsTest finished: " + (4 - failed) + "/4 passed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static boolean testResetSetsZeroMoves() {
        GameStats stats = new GameStats();
        stats.incrementMoves();
        stats.reset();
        return assertEquals(0, stats.getMoves(), "Reset should set moves to 0");
    }

    private static boolean testIncrementMovesIncreasesCounter() {
        GameStats stats = new GameStats();
        stats.reset();
        stats.incrementMoves();
        return assertEquals(1, stats.getMoves(), "incrementMoves should increase move count");
    }

    private static boolean testEndGameStopsTimer() {
        GameStats stats = new GameStats();
        stats.reset();
        stats.incrementMoves();
        stats.endGame();
        long time1 = stats.getTimeInSeconds();
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored) {
        }
        long time2 = stats.getTimeInSeconds();
        return assertEquals(time1, time2, "Time after endGame should not increase");
    }

    private static boolean testFormattedTimeHasColon() {
        GameStats stats = new GameStats();
        stats.reset();
        String formatted = stats.getFormattedTime();
        return assertTrue(formatted.contains(":"), "Formatted time should contain ':'");
    }

    private static boolean assertTrue(boolean condition, String message) {
        if (!condition) {
            System.err.println("FAIL: " + message);
            return false;
        }
        return true;
    }

    private static boolean assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            System.err.println("FAIL: " + message + " (expected=" + expected + ", actual=" + actual + ")");
            return false;
        }
        return true;
    }
}
