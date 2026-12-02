import java.util.Arrays;

/**
 * Runs a Sorter once, as fast as possible, and records every array operation it
 * performs. The visualizer then plays the recording back at whatever speed you like,
 * which is what makes pause, step and rewind possible.
 *
 * You do NOT need to edit this file.
 */
final class Recording {
    static final int READ = 0, WRITE = 1, SWAP = 2, COMPARE = 3;

    /** Stops runaway algorithms (usually an infinite loop) from eating all memory. */
    static final int MAX_OPS = 3_000_000;
    static final long TIME_LIMIT_MS = 5_000;

    // One entry per operation, stored as parallel arrays to keep millions of ops cheap.
    // WRITE: i = index, oldVal/newVal = values.   SWAP, COMPARE: i and j.   READ: i.
    private int[] kind = new int[1024], i = new int[1024], j = new int[1024];
    private int[] oldVal = new int[1024], newVal = new int[1024];
    private int size;
    private volatile boolean abandoned;

    final int[] input;
    int[] output;
    /** Whatever the sort threw (or a message explaining why it was stopped), else null. */
    Throwable error;
    String errorMessage;

    private Recording(int[] input) {
        this.input = input.clone();
    }

    static Recording run(Sorter sorter, int[] input) {
        Recording rec = new Recording(input);
        SortArray a = new SortArray(input, rec);
        Throwable[] thrown = new Throwable[1];

        Thread t = new Thread(() -> {
            try {
                sorter.sort(a);
            } catch (Abandoned e) {
                // stopped by the time limit; message already set below
            } catch (TooManyOps e) {
                rec.errorMessage = e.getMessage();
            } catch (Throwable e) {
                thrown[0] = e;
            }
        }, "sorter");
        t.setDaemon(true);
        t.start();
        try {
            t.join(TIME_LIMIT_MS);
        } catch (InterruptedException ignored) {
        }

        synchronized (rec) {
            if (t.isAlive()) {
                rec.abandoned = true;
                rec.errorMessage = "Your sort was still running after " + TIME_LIMIT_MS / 1000
                        + " seconds, so it was stopped. Is there an infinite loop?";
            } else if (thrown[0] != null) {
                rec.error = thrown[0];
                rec.errorMessage = describe(thrown[0]);
            }
            rec.output = a.snapshot();
        }
        return rec;
    }

    synchronized void add(int k, int a, int b, int oldV, int newV) {
        if (abandoned) {
            throw new Abandoned();
        }
        if (size == MAX_OPS) {
            throw new TooManyOps("Your sort used more than " + String.format("%,d", MAX_OPS)
                    + " array operations, so it was stopped. Is there an infinite loop?");
        }
        if (size == kind.length) {
            int cap = size * 2;
            kind = Arrays.copyOf(kind, cap);
            i = Arrays.copyOf(i, cap);
            j = Arrays.copyOf(j, cap);
            oldVal = Arrays.copyOf(oldVal, cap);
            newVal = Arrays.copyOf(newVal, cap);
        }
        kind[size] = k;
        i[size] = a;
        j[size] = b;
        oldVal[size] = oldV;
        newVal[size] = newV;
        size++;
    }

    int size() { return size; }
    int kind(int op) { return kind[op]; }
    int i(int op) { return i[op]; }
    int j(int op) { return j[op]; }
    int oldVal(int op) { return oldVal[op]; }
    int newVal(int op) { return newVal[op]; }

    /** True if the output is in ascending order and contains exactly the input values. */
    boolean isCorrect() {
        for (int k = 1; k < output.length; k++) {
            if (output[k - 1] > output[k]) {
                return false;
            }
        }
        return isPermutationOfInput();
    }

    boolean isPermutationOfInput() {
        int[] a = input.clone(), b = output.clone();
        Arrays.sort(a);
        Arrays.sort(b);
        return Arrays.equals(a, b);
    }

    /** "ArrayIndexOutOfBoundsException: Index 10 out of bounds for length 10 (at InsertionSort.java:17)" */
    private static String describe(Throwable e) {
        String msg = e.getClass().getSimpleName();
        if (e.getMessage() != null) {
            msg += ": " + e.getMessage();
        }
        for (StackTraceElement f : e.getStackTrace()) {
            String c = f.getClassName();
            if (c.equals("SortArray") || c.equals("Recording") || c.startsWith("java.")) {
                continue;
            }
            if (f.getFileName() != null && f.getLineNumber() > 0) {
                msg += "  (at " + f.getFileName() + ":" + f.getLineNumber() + ")";
            }
            break;
        }
        return msg;
    }

    private static final class TooManyOps extends RuntimeException {
        TooManyOps(String message) {
            super(message, null, false, false);
        }
    }

    private static final class Abandoned extends RuntimeException {
        Abandoned() {
            super(null, null, false, false);
        }
    }
}
