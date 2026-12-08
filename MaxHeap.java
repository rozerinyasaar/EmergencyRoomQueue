// Array-based binary heap of the waiting patients.
// The patient who must be treated first is always at index 0.
// For the element at index i: parent = (i - 1) / 2, children = 2i + 1 and 2i + 2.
// Every move also updates Patient.heapIndex, so RAISE can find a patient without searching.
public class MaxHeap {

    private static final int INITIAL_CAPACITY = 16;

    private Patient[] items;
    private int size;

    public MaxHeap() {
        items = new Patient[INITIAL_CAPACITY];
        size = 0;
    }

    public int size() {
        return size;
    }

    // Adds a waiting patient. O(log n).
    public void insert(Patient patient) {
        if (size == items.length) {
            grow();
        }
        place(patient, size);
        size++;
        moveUp(size - 1);
    }

    // Removes and returns the patient to treat next, or null if nobody is waiting. O(log n).
    public Patient removeFirst() {
        if (size == 0) {
            return null;
        }
        Patient first = items[0];
        size--;
        Patient last = items[size];
        items[size] = null;
        if (size > 0) {
            // The last element fills the empty root and then sinks to its place.
            place(last, 0);
            moveDown(0);
        }
        first.heapIndex = -1;
        return first;
    }

    // Moves the element up while it comes before its parent.
    // Call this after raising the priority of a patient. O(log n).
    public void moveUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (!items[index].comesBefore(items[parent])) {
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    // Returns the waiting patients in array order (not sorted).
    // REPORT sorts this copy, so the heap itself does not change. O(n).
    public Patient[] copy() {
        Patient[] result = new Patient[size];
        for (int i = 0; i < size; i++) {
            result[i] = items[i];
        }
        return result;
    }

    // Moves the element down while one of its children comes before it. O(log n).
    private void moveDown(int index) {
        while (2 * index + 1 < size) {
            int child = 2 * index + 1;
            int right = child + 1;
            if (right < size && items[right].comesBefore(items[child])) {
                child = right;
            }
            if (!items[child].comesBefore(items[index])) {
                return;
            }
            swap(index, child);
            index = child;
        }
    }

    private void swap(int i, int j) {
        Patient temp = items[i];
        place(items[j], i);
        place(temp, j);
    }

    private void place(Patient patient, int index) {
        items[index] = patient;
        patient.heapIndex = index;
    }

    // Doubles the array when it is full.
    private void grow() {
        Patient[] bigger = new Patient[items.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }
}
