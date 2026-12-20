package airline.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Generic sorting utility. Works for ANY element type T (Flight, Passenger, String, ...)
 * because the ordering is supplied either by T itself (Comparable) or by a Comparator.
 * Implementation: stable top-down merge sort, O(n log n).
 */
public final class GenericSorter {

    private GenericSorter() {
        // utility class
    }

    /** Sorts in place using the elements' natural order (T implements Comparable). */
    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        sort(list, Comparator.naturalOrder());
    }

    /** Sorts in place using a custom Comparator. */
    public static <T> void sort(List<T> list, Comparator<? super T> comparator) {
        if (list == null) {
            throw new IllegalArgumentException("List to sort must not be null.");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator must not be null.");
        }
        if (list.size() < 2) {
            return;
        }
        List<T> copy = new ArrayList<>(list);
        mergeSort(copy, 0, copy.size(), comparator);
        for (int i = 0; i < copy.size(); i++) {
            list.set(i, copy.get(i));
        }
    }

    /** Returns a new sorted list (natural order) and leaves the original untouched. */
    public static <T extends Comparable<? super T>> List<T> sortedCopy(List<T> list) {
        return sortedCopy(list, Comparator.naturalOrder());
    }

    /** Returns a new sorted list (custom order) and leaves the original untouched. */
    public static <T> List<T> sortedCopy(List<T> list, Comparator<? super T> comparator) {
        if (list == null) {
            throw new IllegalArgumentException("List to sort must not be null.");
        }
        List<T> copy = new ArrayList<>(list);
        sort(copy, comparator);
        return copy;
    }

    private static <T> void mergeSort(List<T> a, int from, int to, Comparator<? super T> c) {
        if (to - from < 2) {
            return;
        }
        int mid = (from + to) >>> 1;
        mergeSort(a, from, mid, c);
        mergeSort(a, mid, to, c);
        merge(a, from, mid, to, c);
    }

    private static <T> void merge(List<T> a, int from, int mid, int to, Comparator<? super T> c) {
        List<T> merged = new ArrayList<>(to - from);
        int i = from;
        int j = mid;
        while (i < mid && j < to) {
            // <= keeps equal elements in original order (stable sort)
            if (c.compare(a.get(i), a.get(j)) <= 0) {
                merged.add(a.get(i++));
            } else {
                merged.add(a.get(j++));
            }
        }
        while (i < mid) {
            merged.add(a.get(i++));
        }
        while (j < to) {
            merged.add(a.get(j++));
        }
        for (int k = 0; k < merged.size(); k++) {
            a.set(from + k, merged.get(k));
        }
    }
}
