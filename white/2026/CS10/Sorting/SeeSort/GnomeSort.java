/**
 * A complete example so you can see how SortArray is used.
 *
 * Gnome sort walks forward through the array. Whenever two neighbors are
 * out of order it swaps them and takes one step back; otherwise it steps forward.
 */
public class GnomeSort implements Sorter {
    public void sort(SortArray a) {
        int i = 1;
        while (i < a.length()) {
            if (i == 0 || a.get(i - 1) <= a.get(i)) {
                i++;
            } else {
                a.swap(i - 1, i);
                i--;
            }
        }
    }
}
