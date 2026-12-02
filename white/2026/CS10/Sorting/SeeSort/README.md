# Sort Visualizer

Write a sorting algorithm in Java and watch every read and write happen on a bar graph.

## Running it

From an IDE, open the folder and run `src/Main.java`. From a terminal:

```
javac -d out src/*.java && java -cp out Main
```

Needs Java 17 or newer.

## For students

### Your job

Fill in the `sort` method in `SelectionSort.java`, `InsertionSort.java` and `BubbleSort.java`.
`GnomeSort.java` is a finished example you can copy patterns from.

### Use `SortArray` like an `int[]`

You can't use `a[i]` here. Use method calls instead, so the visualizer can see each access:

| Instead of              | Write                   |
|-------------------------|-------------------------|
| `arr.length`            | `a.length()`            |
| `int x = arr[i];`       | `int x = a.get(i);`     |
| `arr[i] = x;`           | `a.set(i, x);`          |

There are also two shortcuts:

- `a.swap(i, j)` exchanges two values in one step.
- `a.compare(i, j)` is negative if `a[i] < a[j]`, 0 if they're equal, positive if `a[i] > a[j]`.

Local variables like `int key = a.get(i);` are fine. Only the array itself is animated.
`System.out.println(a)` prints the array without animating it, which is handy for debugging.

### The window

- **Play / Pause** (Space), **step** (← →), **rewind / end** (Home / End). You can also drag the timeline.
- Colors: **yellow** = read, **red** = write or swap, **purple** = compare.
- When the animation ends, the bars turn **green** if the array is sorted. Otherwise each **red**
  bar is smaller than the bar to its left.
- If your code throws an exception, the message and line number appear at the bottom.
  Infinite loops are stopped automatically.

### Questions to answer

1. Run each algorithm on **Random**, **Reversed**, and **Already sorted** data at size 50.
   Record reads, writes and swaps in a table. Which algorithm does the fewest writes? Which one
   gets the most benefit from already-sorted data?
2. Double the size from 50 to 100. By about how much does the number of reads grow? What does
   that tell you about the running time?
3. Selection sort always does about the same number of reads, whatever the data. Why?
4. Write insertion sort twice: once with `swap`, once with `get`/`set` and a `key` variable.
   Compare the write counts.
5. Try **Few unique values**. Does any algorithm move equal values past each other?

### Extensions

Merge sort and quicksort work too. Recursion is fine, and you can use a plain `int[]` as scratch
space (it just won't be animated). Add your class to `Main.java` with one more `.add(...)` line.

## For teachers

- `solutions/` contains reference `SelectionSort`, `InsertionSort`, `BubbleSort`, `MergeSort` and
  `QuickSort`. They use the same class names as the student stubs, so copy one into `src/` to demo
  it. Don't hand that folder out.
- Students only edit their sort files and `Main.java`. The other files (`SortArray`, `Sorter`,
  `Recording`, `SortVisualizer`) are the framework.
- How it works: when you pick an algorithm or data set, the sort runs right away at full speed and
  every `get`/`set`/`swap`/`compare` is recorded, up to 3 million operations or 5 seconds. The window
  then plays the recording back. That's why stepping backward and scrubbing work, and why any
  `println` output shows up in the console before the animation plays.
- The final check verifies both that the array is in order and that it still holds the original
  values. A student who writes `a.set(i, i)` doesn't get credit.
