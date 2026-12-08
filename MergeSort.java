// Merge sort for REPORT: puts patients in the order they would be treated.
// O(n log n) in every case, O(n) extra memory.
public class MergeSort {

    public static void sort(Patient[] items) {
        Patient[] temp = new Patient[items.length]; // one buffer shared by all merges
        sort(items, temp, 0, items.length);
    }

    // Sorts items[from] .. items[to - 1].
    private static void sort(Patient[] items, Patient[] temp, int from, int to) {
        if (to - from < 2) {
            return; // zero or one element is already sorted
        }
        int mid = (from + to) / 2;
        sort(items, temp, from, mid);
        sort(items, temp, mid, to);
        merge(items, temp, from, mid, to);
    }

    // Combines the two sorted halves [from, mid) and [mid, to).
    private static void merge(Patient[] items, Patient[] temp, int from, int mid, int to) {
        for (int i = from; i < to; i++) {
            temp[i] = items[i];
        }
        int left = from;
        int right = mid;
        for (int i = from; i < to; i++) {
            // Take from the right half if the left half is used up,
            // or if the right patient must be treated before the left one.
            if (left >= mid || (right < to && temp[right].comesBefore(temp[left]))) {
                items[i] = temp[right++];
            } else {
                items[i] = temp[left++];
            }
        }
    }
}
