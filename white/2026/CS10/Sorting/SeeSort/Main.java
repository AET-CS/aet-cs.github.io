/**
 * Run this file to open the visualizer.
 *
 * To add your own algorithm, write a class that implements Sorter
 * and add one line below.
 */
public class Main {
    public static void main(String[] args) {
        new SortVisualizer()
                .add("Gnome Sort (example)", new GnomeSort())
                .add("Selection Sort", new SelectionSort())
                .add("Insertion Sort", new InsertionSort())
                .add("Bubble Sort", new BubbleSort())
                .show();
    }
}
