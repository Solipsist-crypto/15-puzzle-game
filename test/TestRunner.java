public class TestRunner {
    public static void main(String[] args) {
        System.out.println("Running unit tests...");
        run("GameBoardTest");
        run("GameStatsTest");
        System.out.println("All tests completed.");
    }

    private static void run(String className) {
        try {
            ProcessBuilder builder = new ProcessBuilder(
                "java",
                "-cp",
                "bin",
                className
            );
            builder.inheritIO();
            Process process = builder.start();
            int exit = process.waitFor();
            if (exit != 0) {
                System.err.println(className + " failed with exit code " + exit);
            }
        } catch (Exception e) {
            System.err.println("Cannot run " + className + ": " + e.getMessage());
        }
    }
}
