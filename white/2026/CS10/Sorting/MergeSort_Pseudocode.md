# Merge Sort — Pseudocode

Merge sort splits the array in half, sorts each half, then merges the two sorted halves into one sorted run.

## `sort(a)`

```
sort(a):
    mergeSort(a, 0, length(a) - 1)
```

## `mergeSort(a, lo, hi)`

Sorts `a[lo..hi]`, both ends included.

```
mergeSort(a, lo, hi):
    if lo >= hi:                     // 0 or 1 element: already sorted
        return
    mid ← (lo + hi) / 2
    mergeSort(a, lo, mid)            // sort left half
    mergeSort(a, mid + 1, hi)        // sort right half
    merge(a, lo, mid, hi)            // combine the two sorted halves
```

## `merge(a, lo, mid, hi)`

`a[lo..mid]` and `a[mid+1..hi]` are each sorted. Merges them into `a[lo..hi]`.

```
merge(a, lo, mid, hi):
    temp ← new array of size (hi - lo + 1)
    i ← lo          // front of left half
    j ← mid + 1     // front of right half

    while both halves have elements left:
        if a[i] <= a[j]:
            append a[i] to temp; i ← i + 1
        else:
            append a[j] to temp; j ← j + 1

    append the rest of the left half to temp    // only one half
    append the rest of the right half to temp   // still has elements

    copy temp back into a[lo..hi]
```
