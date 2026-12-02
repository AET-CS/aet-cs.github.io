/**
 * An array of ints that remembers every time you look at it or change it,
 * so the visualizer can animate your algorithm step by step.
 *
 * Use it exactly like an int[] -- just with method calls instead of brackets:
 *
 *     int[] arr                    SortArray a
 *     ----------------------       ----------------------
 *     arr.length                   a.length()
 *     int x = arr[i];              int x = a.get(i);
 *     arr[i] = x;                  a.set(i, x);
 *
 * Two optional helpers do the common jobs in one animated step:
 *
 *     a.swap(i, j);                exchange the values at i and j
 *     a.compare(i, j)              negative if a[i] < a[j], 0 if equal, positive if a[i] > a[j]
 *
 * You do NOT need to edit this file.
 */
public final class SortArray {
    private final int[] data;
    private final Recording rec;

    SortArray(int[] values, Recording rec) {
        this.data = values.clone();
        this.rec = rec;
    }

    /** The number of elements, like arr.length. */
    public int length() {
        return data.length;
    }

    /** Returns the value at index i, like arr[i]. Counts as one read. */
    public int get(int i) {
        checkIndex(i);
        rec.add(Recording.READ, i, -1, 0, 0);
        return data[i];
    }

    /** Stores value at index i, like arr[i] = value. Counts as one write. */
    public void set(int i, int value) {
        checkIndex(i);
        rec.add(Recording.WRITE, i, -1, data[i], value);
        data[i] = value;
    }

    /** Exchanges the values at i and j. Counts as one swap (2 reads + 2 writes). */
    public void swap(int i, int j) {
        checkIndex(i);
        checkIndex(j);
        rec.add(Recording.SWAP, i, j, 0, 0);
        int tmp = data[i];
        data[i] = data[j];
        data[j] = tmp;
    }

    /**
     * Compares the values at i and j. Counts as one comparison (2 reads).
     * Returns a negative number if a[i] < a[j], zero if they are equal,
     * and a positive number if a[i] > a[j].
     */
    public int compare(int i, int j) {
        checkIndex(i);
        checkIndex(j);
        rec.add(Recording.COMPARE, i, j, 0, 0);
        return Integer.compare(data[i], data[j]);
    }

    /** For debugging with System.out.println(a). Not animated and not counted. */
    @Override
    public String toString() {
        return java.util.Arrays.toString(data);
    }

    int[] snapshot() {
        return data.clone();
    }

    private void checkIndex(int i) {
        if (i < 0 || i >= data.length) {
            throw new ArrayIndexOutOfBoundsException(
                    "Index " + i + " out of bounds for length " + data.length);
        }
    }
}
