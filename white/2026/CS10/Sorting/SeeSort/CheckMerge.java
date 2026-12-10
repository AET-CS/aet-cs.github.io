import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Submission checker for MergeSort in the SeeSort project.
 *
 * Run this file (it has its own main). It does five things:
 *
 * 1. merge(): calls your merge(a, lo, mid, hi) directly on hand-picked pairs
 * of sorted lists (one empty, one all smaller, duplicates, ...) and explains
 * any failure in detail. 2. Correctness: runs your MergeSort on thousands of
 * arrays (many sizes, shapes, duplicates, negatives, empty arrays) and checks
 * that the result is sorted and still holds exactly the original values. 3.
 * Counts: prints reads, writes, swaps and compares for each kind of data,
 * counted the same way the visualizer counts them, next to n log2 n for
 * comparison. 4. Growth: doubles the array size and shows how much the work
 * grows. About 2.3x means the work grows like n log n; about 4x means n
 * squared. 5. A hint about whether it behaves like a merge sort.
 *
 * You do NOT need to edit this file.
 */
public class CheckMerge {
    private static final String NAME = "Merge";
    private static final String[] SHAPES = { "Random", "Reversed", "Nearly sorted", "Sorted", "Few unique" };
    private static final int TABLE_SIZE = 100;
    private static final long SEED = 20261202L;

    public static void main(String[] args) {
        Sorter sorter = new MergeSort();

        System.out.println("=== 1. merge() on its own ===");
        boolean mergePassed = checkMerge();

        System.out.println();
        System.out.println("=== 2. Correctness of the whole sort ===");
        if (!mergePassed) {
            System.out.println("(merge() has a bug, so expect the sort to fail too. Fix merge() first.)");
        }
        boolean passed = checkCorrectness(NAME, sorter);

        if (passed) {
            System.out.println();
            System.out.println("=== 3. Operation counts, n = " + TABLE_SIZE
                    + "  (n log2 n = " + Math.round(nLogN(TABLE_SIZE)) + ") ===");
            printCountTable(sorter);

            System.out.println();
            System.out.println("=== 4. Growth: total reads at n = 200 divided by reads at n = 100 ===");
            System.out.println("    (n log n grows about 2.3x, n squared about 4x, n about 2x)");
            printGrowthTable(sorter);

            System.out.println();
            System.out.println("=== 5. Does it look like merge sort? (a hint, not a grade) ===");
            System.out.printf("%-10s %s%n", NAME, fingerprint(sorter));
        } else {
            System.out.println();
            System.out.println("Sections 3-5 skipped (failed correctness)");
        }

        System.out.println();
        System.out.println(mergePassed ? "ALL MERGE TESTS PASSED" : "SOME MERGE TESTS FAILED -- see section 1");
        if (passed) {
            System.out.println("ALL CORRECTNESS TESTS PASSED");
        } else {
            System.out.println("SOME CORRECTNESS TESTS FAILED -- see section 2");
        }

        double grade = passed ? 100.0 : 0.0;
        System.out.println(String.format("GRADE: %.2f", grade));
    }

    // ------------------------------------------------------------ merge tests

    /** Values placed around the merge range. Merge must never move or read them. */
    private static final int[] PAD = { 901, 902, 903, 904, 905 };

    /** One hand-picked test: A is the left sorted half, B the right sorted half. */
    private record MergeCase(String name, int[] a, int[] b) {
    }

    private static int[] arr(int... v) {
        return v;
    }

    private static final MergeCase[] MERGE_CASES = {
            new MergeCase("one each, already in order", arr(1), arr(2)),
            new MergeCase("one each, out of order", arr(2), arr(1)),
            new MergeCase("interleaved, same length", arr(1, 3, 5, 7), arr(2, 4, 6, 8)),
            new MergeCase("all of A less than all of B", arr(1, 2, 3), arr(4, 5, 6)),
            new MergeCase("all of B less than all of A", arr(4, 5, 6), arr(1, 2, 3)),
            new MergeCase("A longer than B", arr(1, 2, 4, 7, 9), arr(3, 8)),
            new MergeCase("B longer than A", arr(5), arr(1, 2, 3, 4, 6)),
            new MergeCase("A runs out first, B has leftovers", arr(1, 2), arr(3, 4, 5, 6)),
            new MergeCase("B runs out first, A has leftovers", arr(3, 4, 5, 6), arr(1, 2)),
            new MergeCase("A's one value is bigger than all of B", arr(10), arr(1, 2, 3)),
            new MergeCase("B's one value is smaller than all of A", arr(2, 3, 4), arr(1)),
            new MergeCase("duplicates across the halves", arr(1, 2, 2, 5), arr(2, 2, 3)),
            new MergeCase("every value equal", arr(7, 7, 7), arr(7, 7)),
            new MergeCase("negative numbers", arr(-5, -1, 3), arr(-4, 0, 10)),
            new MergeCase("extreme int values", arr(Integer.MIN_VALUE, 0, Integer.MAX_VALUE),
                    arr(Integer.MIN_VALUE, Integer.MAX_VALUE)),
    };

    /** mergeSort never calls merge with an empty half, but a careful merge still handles it. */
    private static final MergeCase[] EMPTY_CASES = {
            new MergeCase("A is empty", arr(), arr(1, 2, 3)),
            new MergeCase("B is empty", arr(1, 2, 3), arr()),
            new MergeCase("both empty", arr(), arr()),
    };

    /** Runs every merge test. Returns true if all pass. */
    private static boolean checkMerge() {
        Method merge;
        try {
            merge = MergeSort.class.getDeclaredMethod("merge", SortArray.class, int.class, int.class, int.class);
            merge.setAccessible(true);
        } catch (NoSuchMethodException e) {
            System.out.println("Could not find   merge(SortArray a, int lo, int mid, int hi)   in MergeSort.");
            System.out.println("Merge tests skipped. Name and declare your merge method exactly like that.");
            return false;
        }

        System.out.println("A = left half a[lo..mid], B = right half a[mid+1..hi], both ends included.");
        System.out.println("Each is sorted before the call; after the call a[lo..hi] should be sorted.");
        int failures = 0;
        int tests = 0;

        System.out.println();
        System.out.println("-- Hand-picked cases, merging the whole array (lo = 0, hi = length - 1)");
        for (MergeCase c : MERGE_CASES) {
            tests++;
            if (!runMergeCase(merge, c.name, c.a, c.b, 0, 0, true)) {
                failures++;
            }
        }

        System.out.println();
        System.out.println("-- Same cases, inside a bigger array (lo > 0, hi < length - 1)");
        System.out.println("   The 90x values around the range belong to someone else: merge must not touch them.");
        for (MergeCase c : MERGE_CASES) {
            tests++;
            if (!runMergeCase(merge, c.name, c.a, c.b, 3, 2, true)) {
                failures++;
            }
        }

        System.out.println();
        System.out.println("-- Edge cases: one half empty (mid = lo - 1, or mid = hi)");
        System.out.println("   mergeSort never does this, so failures here are a warning, not a bug in your sort.");
        for (MergeCase c : EMPTY_CASES) {
            runMergeCase(merge, c.name, c.a, c.b, 2, 2, true);
        }

        System.out.println();
        System.out.println("-- 2,000 random pairs of sorted lists (stops at the first failure)");
        Random r = new Random(SEED);
        int randomPassed = 0;
        for (int trial = 0; trial < 2000; trial++) {
            int[] a = randomSorted(r, 1 + r.nextInt(12));
            int[] b = randomSorted(r, 1 + r.nextInt(12));
            tests++;
            if (!runMergeCase(merge, "random #" + (trial + 1), a, b, r.nextInt(4), r.nextInt(4), false)) {
                failures++;
                break;
            }
            randomPassed++;
        }
        if (randomPassed == 2000) {
            System.out.println("  PASS  all 2,000 random merges");
        }

        System.out.println();
        if (failures == 0) {
            System.out.printf("merge()    PASS (%,d tests)%n", tests);
        } else {
            System.out.printf("merge()    FAIL (%d failed -- read the first FAIL above, fix it, run again)%n", failures);
        }
        return failures == 0;
    }

    private static int[] randomSorted(Random r, int n) {
        int range = r.nextBoolean() ? 6 : 100; // small range gives lots of duplicates
        int[] a = new int[n];
        for (int k = 0; k < n; k++) {
            a[k] = r.nextInt(range) - range / 4;
        }
        Arrays.sort(a);
        return a;
    }

    /**
     * Builds [padLeft values] + A + B + [padRight values], calls merge on the A+B
     * part, and checks it. Prints one line on a pass (if verbose) and a detailed
     * report on a failure.
     */
    private static boolean runMergeCase(Method merge, String name, int[] A, int[] B, int padLeft, int padRight,
            boolean verbose) {
        int n = padLeft + A.length + B.length + padRight;
        int[] before = new int[n];
        for (int k = 0; k < padLeft; k++) {
            before[k] = PAD[k];
        }
        System.arraycopy(A, 0, before, padLeft, A.length);
        System.arraycopy(B, 0, before, padLeft + A.length, B.length);
        for (int k = 0; k < padRight; k++) {
            before[padLeft + A.length + B.length + k] = PAD[PAD.length - padRight + k];
        }
        int lo = padLeft;
        int mid = lo + A.length - 1;
        int hi = mid + B.length;

        int[] expected = before.clone();
        Arrays.sort(expected, lo, hi + 1);

        Recording rec = Recording.run(sa -> callMerge(merge, sa, lo, mid, hi), before);
        boolean ok = rec.errorMessage == null && Arrays.equals(rec.output, expected);

        if (ok) {
            if (verbose) {
                System.out.printf("  PASS  %-40s A=%s B=%s -> %s%n", name, show(A), show(B),
                        show(Arrays.copyOfRange(rec.output, lo, hi + 1)));
            }
            return true;
        }

        System.out.printf("  FAIL  %s%n", name);
        System.out.printf("          call:            merge(a, lo=%d, mid=%d, hi=%d)%n", lo, mid, hi);
        System.out.println("          A = a[lo..mid]:  " + show(A));
        System.out.println("          B = a[mid+1..hi]: " + show(B));
        System.out.println("          array before:    " + show(before));
        System.out.println("          expected after:  " + show(expected));
        System.out.println("          your array:      " + show(rec.output));
        for (String hint : diagnose(before, rec.output, expected, A, B, lo, hi, rec.errorMessage)) {
            System.out.println("          -> " + hint);
        }
        return false;
    }

    /** Calls the student's private merge, passing their exceptions straight through. */
    private static void callMerge(Method merge, SortArray sa, int lo, int mid, int hi) {
        try {
            merge.invoke(new MergeSort(), sa, lo, mid, hi);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException re) {
                throw re;
            }
            if (cause instanceof Error err) {
                throw err;
            }
            throw new RuntimeException(cause);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /** Plain-English guesses about what went wrong. */
    private static List<String> diagnose(int[] before, int[] out, int[] expected, int[] A, int[] B, int lo,
            int hi, String error) {
        List<String> hints = new ArrayList<>();
        if (error != null) {
            hints.add("error: " + error);
            if (error.contains("out of bounds") || error.contains("OutOfBounds")) {
                hints.add("An index went past the end of an array. A is a[lo..mid] and B is a[mid+1..hi],"
                        + " both ends included,");
                hints.add("so i starts at lo, j starts at mid + 1, and the loops need  i <= mid  and  j <= hi.");
                hints.add("If temp overflowed, check that its size is hi - lo + 1.");
            }
            return hints;
        }

        for (int k = 0; k < out.length; k++) {
            if (out[k] != expected[k]) {
                hints.add(String.format("first wrong spot is index %d: expected %d, got %d", k, expected[k], out[k]));
                break;
            }
        }

        List<Integer> outside = new ArrayList<>();
        for (int k = 0; k < out.length; k++) {
            if ((k < lo || k > hi) && out[k] != before[k]) {
                outside.add(k);
            }
        }
        if (!outside.isEmpty()) {
            hints.add("merge changed index " + outside + ", which is outside lo..hi = " + lo + ".." + hi
                    + ". Merge must only touch its own range.");
            if (lo > 0) {
                hints.add("When copying temp back, write to a.set(lo + t, ...), not a.set(t, ...).");
            }
        }

        int[] region = Arrays.copyOfRange(out, lo, hi + 1);
        int[] beforeRegion = Arrays.copyOfRange(before, lo, hi + 1);
        if (Arrays.equals(region, beforeRegion)) {
            hints.add("a[lo..hi] is exactly what it was before the call. Either the merged result was"
                    + " never written back into a,");
            hints.add("or the main loop stopped too early and A and B were just copied over in their"
                    + " old order (check  i <= mid  and  j <= hi).");
            return hints;
        }

        int[] want = Arrays.copyOfRange(expected, lo, hi + 1);
        int[] missing = multisetMinus(want, region);
        int[] extra = multisetMinus(region, want);
        if (missing.length == 0 && extra.length == 0) {
            hints.add("Every value is still there, just in the wrong order. Check the comparison:"
                    + " take A's front value when it is <= B's front value.");
            return hints;
        }
        if (missing.length > 0) {
            hints.add("these values got lost: " + show(missing));
            // The leftover-loop hint only fits if everything before the lost values came out right.
            int good = want.length - missing.length;
            boolean prefixOk = Arrays.equals(Arrays.copyOf(region, good), Arrays.copyOf(want, good));
            if (!prefixOk) {
                // no leftover hint
            } else if (isTailOf(missing, A)) {
                hints.add("They are the last values of A. When B runs out first, the leftover A values"
                        + " still have to be copied.");
            } else if (isTailOf(missing, B)) {
                hints.add("They are the last values of B. When A runs out first, the leftover B values"
                        + " still have to be copied.");
            }
        }
        if (extra.length > 0) {
            hints.add("these values showed up too many times or came from nowhere: " + show(extra));
            for (int v : extra) {
                if (v >= PAD[0] && v <= PAD[PAD.length - 1]) {
                    hints.add(v + " lives outside lo..hi, so a loop read past mid or hi (or started"
                            + " before lo).");
                    break;
                }
            }
            if (contains(extra, 0) && !contains(want, 0)) {
                hints.add("Extra 0s usually mean part of temp was never filled in"
                        + " (a leftover loop was skipped, or k was not advanced).");
            }
        }
        return hints;
    }

    /** Values in x that are not matched by a value in y, counting repeats. */
    private static int[] multisetMinus(int[] x, int[] y) {
        int[] xs = x.clone();
        int[] ys = y.clone();
        Arrays.sort(xs);
        Arrays.sort(ys);
        List<Integer> result = new ArrayList<>();
        int j = 0;
        for (int v : xs) {
            while (j < ys.length && ys[j] < v) {
                j++;
            }
            if (j < ys.length && ys[j] == v) {
                j++;
            } else {
                result.add(v);
            }
        }
        return result.stream().mapToInt(Integer::intValue).toArray();
    }

    /** True if the values in part (in any order) are exactly the last part.length values of whole. */
    private static boolean isTailOf(int[] part, int[] whole) {
        if (part.length == 0 || part.length > whole.length) {
            return false;
        }
        int[] tail = Arrays.copyOfRange(whole, whole.length - part.length, whole.length);
        int[] p = part.clone();
        Arrays.sort(p);
        Arrays.sort(tail);
        return Arrays.equals(p, tail);
    }

    private static boolean contains(int[] a, int v) {
        for (int x : a) {
            if (x == v) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------ correctness

    /** Runs the sorter on every test array. Prints PASS, or the first failure. */
    private static boolean checkCorrectness(String name, Sorter sorter) {
        Random r = new Random(SEED);
        int tests = 0;

        // Every shape at every size from 0 to 40, several times each.
        for (int n = 0; n <= 40; n++) {
            for (int shape = 0; shape < SHAPES.length; shape++) {
                for (int trial = 0; trial < 6; trial++) {
                    tests++;
                    if (!passes(name, sorter, makeData(shape, n, r))) {
                        return false;
                    }
                }
            }
        }

        // Bigger arrays, including powers of two and sizes just off them.
        int[] bigSizes = { 63, 64, 65, 100, 127, 128, 129, 250, 500, 1000, 1023, 1024, 1025 };
        for (int n : bigSizes) {
            for (int shape = 0; shape < SHAPES.length; shape++) {
                tests++;
                if (!passes(name, sorter, makeData(shape, n, r))) {
                    return false;
                }
            }
        }

        // Special cases: all equal, negatives, extreme values, wide random values.
        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + r.nextInt(30);
            int[] a = new int[n];
            for (int k = 0; k < n; k++) {
                switch (trial % 4) {
                case 0 -> a[k] = 7;
                case 1 -> a[k] = r.nextInt(21) - 10;
                case 2 -> a[k] = r.nextBoolean() ? Integer.MAX_VALUE : Integer.MIN_VALUE + r.nextInt(3);
                default -> a[k] = r.nextInt();
                }
            }
            tests++;
            if (!passes(name, sorter, a)) {
                return false;
            }
        }

        System.out.printf("%-10s PASS (%,d tests)%n", name, tests);
        return true;
    }

    /**
     * Sorts one array. Returns true if correct; otherwise prints what went wrong.
     */
    private static boolean passes(String name, Sorter sorter, int[] input) {
        Recording rec = Recording.run(sorter, input);
        if (rec.errorMessage == null && rec.isCorrect()) {
            return true;
        }
        System.out.printf("%-10s FAIL on an array of length %d%n", name, input.length);
        System.out.println("           input:  " + show(input));
        System.out.println("           output: " + show(rec.output));
        if (rec.errorMessage != null) {
            System.out.println("           error:  " + rec.errorMessage);
        } else if (!rec.isPermutationOfInput()) {
            System.out.println("           the output does not hold the same values as the input");
        } else {
            System.out.println("           the output is not in ascending order");
        }
        return false;
    }

    private static String show(int[] a) {
        if (a.length <= 20) {
            return Arrays.toString(a);
        }
        return Arrays.toString(Arrays.copyOf(a, 20)).replace("]", ", ...]");
    }

    // ----------------------------------------------------------------- counts

    /**
     * Counts {reads, writes, swaps, compares}, the same way the visualizer does.
     */
    private static int[] count(Sorter sorter, int[] input) {
        Recording rec = Recording.run(sorter, input);
        int[] c = new int[4];
        for (int op = 0; op < rec.size(); op++) {
            int kind = rec.kind(op);
            if (kind == Recording.READ) {
                c[0]++;
            } else if (kind == Recording.WRITE) {
                c[1]++;
            } else if (kind == Recording.SWAP) {
                c[2]++;
                c[0] += 2;
                c[1] += 2;
            } else if (kind == Recording.COMPARE) {
                c[3]++;
                c[0] += 2;
            }
        }
        return c;
    }

    private static void printCountTable(Sorter sorter) {
        System.out.printf("%n  %-15s %9s %9s %9s %9s%n", "", "reads", "writes", "swaps", "compares");
        for (int shape = 0; shape < SHAPES.length; shape++) {
            int[] data = makeData(shape, TABLE_SIZE, new Random(SEED + shape));
            int[] c = count(sorter, data);
            System.out.printf("  %-15s %,9d %,9d %,9d %,9d%n", SHAPES[shape], c[0], c[1], c[2], c[3]);
        }
    }

    private static void printGrowthTable(Sorter sorter) {
        System.out.printf("%-10s", "");
        for (String shape : SHAPES) {
            System.out.printf(" %14s", shape);
        }
        System.out.println();
        System.out.printf("%-10s", NAME);
        for (int shape = 0; shape < SHAPES.length; shape++) {
            System.out.printf(" %13.1fx", growth(sorter, shape));
        }
        System.out.println();
    }

    /** Reads at n = 200 divided by reads at n = 100, for one shape. */
    private static double growth(Sorter sorter, int shape) {
        int small = count(sorter, makeData(shape, 100, new Random(SEED)))[0];
        int big = count(sorter, makeData(shape, 200, new Random(SEED)))[0];
        return (double) big / Math.max(1, small);
    }

    private static double nLogN(int n) {
        return n * Math.log(n) / Math.log(2);
    }

    // ------------------------------------------------------------ fingerprint

    /**
     * A rough guess, from counts alone. Merge sort does n log n work on every
     * shape, sorted and reversed included, so doubling n gives a bit over 2x on
     * all of them. Its writes do not depend on the data at all: every merge
     * writes back its whole range, so the write count is the same for every
     * shape of the same size.
     */
    private static String fingerprint(Sorter sorter) {
        int n = TABLE_SIZE;
        double[] g = new double[SHAPES.length];
        int[] writes = new int[SHAPES.length];
        for (int shape = 0; shape < SHAPES.length; shape++) {
            g[shape] = growth(sorter, shape);
            writes[shape] = count(sorter, makeData(shape, n, new Random(SEED)))[1];
        }

        boolean allNLogN = true;
        boolean anyQuadratic = false;
        for (double x : g) {
            allNLogN = allNLogN && x >= 1.9 && x <= 2.8;
            anyQuadratic = anyQuadratic || x >= 3.2;
        }
        boolean sameWrites = true;
        for (int w : writes) {
            sameWrites = sameWrites && w == writes[0];
        }
        double writesPerNLogN = writes[0] / nLogN(n);

        if (anyQuadratic) {
            return "grows like n squared on some data -- this is not merge sort";
        }
        if (allNLogN && sameWrites && writesPerNLogN >= 0.7 && writesPerNLogN <= 1.3) {
            return "looks like MERGE sort (n log n everywhere, same writes on every shape)";
        }
        if (allNLogN && sameWrites) {
            return "grows like n log n with data-independent writes, but the write count is unusual "
                    + String.format("(%.2f x n log2 n)", writesPerNLogN) + " -- read the code";
        }
        if (allNLogN) {
            return "grows like n log n, but writes change with the data -- not a textbook merge sort";
        }
        return "does not match merge sort -- read the code";
    }

    // ------------------------------------------------------------------- data

    /** Same five shapes as the visualizer's Data menu. */
    private static int[] makeData(int shape, int n, Random r) {
        int[] a = new int[n];
        for (int k = 0; k < n; k++) {
            a[k] = k + 1;
        }
        if (shape == 0) {
            for (int k = n - 1; k > 0; k--) {
                int m = r.nextInt(k + 1);
                int t = a[k];
                a[k] = a[m];
                a[m] = t;
            }
        } else if (shape == 1) {
            for (int k = 0; k < n; k++) {
                a[k] = n - k;
            }
        } else if (shape == 2 && n > 0) {
            for (int s = 0; s < Math.max(1, n / 15); s++) {
                int k = r.nextInt(n);
                int m = Math.min(n - 1, k + 1 + r.nextInt(3));
                int t = a[k];
                a[k] = a[m];
                a[m] = t;
            }
        } else if (shape == 4) {
            for (int k = 0; k < n; k++) {
                a[k] = n * (1 + r.nextInt(4)) / 4;
            }
        }
        return a;
    }
}
