import model.GameBoard;

public class GameBoardTest {
    public static void main(String[] args) {
        int failed = 0;

        failed += testInitialBoardIsSolvable() ? 0 : 1;
        failed += testMoveTileMovesEmptyCell() ? 0 : 1;
        failed += testRandomBoardIsNotAlreadyWin() ? 0 : 1;

        System.out.println("GameBoardTest finished: " + (3 - failed) + "/3 passed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static boolean testInitialBoardIsSolvable() {
        GameBoard board = new GameBoard();
        boolean solvable = isSolvable(board);
        return assertTrue(solvable, "Initial board should be solvable");
    }

    private static boolean testMoveTileMovesEmptyCell() {
        GameBoard board = new GameBoard();
        int[][] state = board.getBoardCopy();
        int emptyRow = -1;
        int emptyCol = -1;

        for (int i = 0; i < state.length; i++) {
            for (int j = 0; j < state[i].length; j++) {
                if (state[i][j] == 0) {
                    emptyRow = i;
                    emptyCol = j;
                    break;
                }
            }
            if (emptyRow != -1) break;
        }

        int targetRow = emptyRow > 0 ? emptyRow - 1 : emptyRow + 1;
        int targetCol = emptyCol;
        int value = board.getTile(targetRow, targetCol);

        boolean moved = board.moveTile(targetRow, targetCol);
        boolean result = assertTrue(moved, "Valid adjacent tile should move");
        result &= assertEquals(0, board.getTile(targetRow, targetCol), "Target cell should become empty after move");
        result &= assertEquals(value, board.getTile(emptyRow, emptyCol), "Previous empty cell should now contain the moved tile");

        return result;
    }

    private static boolean testRandomBoardIsNotAlreadyWin() {
        GameBoard board = new GameBoard();
        boolean win = board.isWin();
        return assertFalse(win, "Random initial board should usually not be a win");
    }

    private static boolean isSolvable(GameBoard board) {
        int[][] state = board.getBoardCopy();
        int[] flat = new int[16];
        int idx = 0;
        for (int i = 0; i < state.length; i++) {
            for (int j = 0; j < state[i].length; j++) {
                flat[idx++] = state[i][j];
            }
        }

        int inversions = 0;
        int emptyRowFromBottom = 0;
        for (int i = 0; i < flat.length; i++) {
            if (flat[i] == 0) {
                emptyRowFromBottom = 4 - (i / 4);
                continue;
            }
            for (int j = i + 1; j < flat.length; j++) {
                if (flat[j] != 0 && flat[i] > flat[j]) {
                    inversions++;
                }
            }
        }
        return (emptyRowFromBottom % 2 == 0) ? (inversions % 2 == 1) : (inversions % 2 == 0);
    }

    private static boolean assertTrue(boolean condition, String message) {
        if (!condition) {
            System.err.println("FAIL: " + message);
            return false;
        }
        return true;
    }

    private static boolean assertFalse(boolean condition, String message) {
        return assertTrue(!condition, message);
    }

    private static boolean assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            System.err.println("FAIL: " + message + " (expected=" + expected + ", actual=" + actual + ")");
            return false;
        }
        return true;
    }
}
