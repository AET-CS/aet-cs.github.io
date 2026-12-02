/**
 * Every sorting algorithm implements this one method.
 *
 *     public class SelectionSort implements Sorter {
 *         public void sort(SortArray a) {
 *             ...
 *         }
 *     }
 *
 * When sort returns, a should be in ascending order (smallest first).
 */
public interface Sorter {
    void sort(SortArray a);
}
