public final class MemoryLab {
    private static final int MIB = 1024 * 1024;
    private static volatile Object retained;
    private static int depth;

    public static void main(String[] args) {
        switch (args[0]) {
            case "stack" -> stack();
            case "heap" -> heap();
            case "strings" -> strings();
            case "gc" -> gc();
            case "integers" -> integers();
            default -> throw new IllegalArgumentException("Unknown experiment");
        }
    }

    private static void stack() {
        try {
            recurse();
        } catch (StackOverflowError expected) {
            System.out.println(expected.getClass().getSimpleName() + " at depth " + depth);
        }
    }

    private static void recurse() {
        depth++;
        recurse();
    }

    private static void heap() {
        byte[][] blocks = new byte[80][];
        int allocated = 0;
        try {
            while (allocated < blocks.length) {
                blocks[allocated] = new byte[MIB];
                allocated++;
            }
            throw new AssertionError("Expected heap allocation to fail with -Xmx64m");
        } catch (OutOfMemoryError expected) {
            java.lang.ref.Reference.reachabilityFence(blocks);
            System.out.println(expected + " after " + allocated + " retained 1 MiB arrays");
        }
    }

    private static void strings() {
        int count = 8_000;
        concatenate(1_000);
        build(1_000);
        long start = System.nanoTime();
        String concatenated = concatenate(count);
        long middle = System.nanoTime();
        String built = build(count);
        long end = System.nanoTime();
        if (!concatenated.equals(built)) {
            throw new AssertionError("String workloads produced different results");
        }
        System.out.printf(java.util.Locale.ROOT, "%d characters; += %.3f ms; StringBuilder %.3f ms%n",
                built.length(), (middle - start) / 1e6, (end - middle) / 1e6);
    }

    private static String concatenate(int count) {
        String value = "";
        for (int index = 0; index < count; index++) {
            value += "x";
        }
        return value;
    }

    private static String build(int count) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < count; index++) {
            builder.append("x");
        }
        return builder.toString();
    }

    private static void gc() {
        for (int index = 0; index < 2_048; index++) {
            retained = new byte[64 * 1024];
        }
        retained = null;
        System.out.println("Finished bounded allocation of 128 MiB in short-lived arrays");
    }

    private static void integers() {
        compare(42);
        compare(1_000);
    }

    private static void compare(int value) {
        Integer first = Integer.valueOf(value);
        Integer second = Integer.valueOf(value);
        System.out.printf("%d: == %s, equals %s%n", value, first == second, first.equals(second));
    }
}
