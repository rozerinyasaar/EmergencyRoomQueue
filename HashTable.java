// Hash table that maps a patient id to its Patient object.
// Collision handling: separate chaining (each bucket is a small singly linked list).
// Patients are never removed: treated patients must stay so that a second
// ADMIT with the same id still answers DUP and STATUS still answers TREATED.
public class HashTable {

    // One entry in a bucket's chain.
    private static class Entry {
        int key;          // patient id
        Patient value;    // the patient
        Entry next;       // next entry in the same bucket

        Entry(int key, Patient value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private Entry[] buckets;
    private int size; // number of stored patients

    public HashTable() {
        buckets = new Entry[INITIAL_CAPACITY];
        size = 0;
    }

    // Bucket index for an id. The bits are mixed first: with a plain id % capacity,
    // ids such as multiples of 65536 would all fall into the same bucket.
    // capacity is always a power of two, so & (capacity - 1) gives 0 .. capacity - 1.
    private int indexFor(int key, int capacity) {
        int h = key * 0x9E3779B1; // multiply by a large odd constant
        h ^= h >>> 16;            // bring the high bits down to the low bits
        return h & (capacity - 1);
    }

    // Returns the patient with this id, or null if it was never admitted.
    // Average O(1).
    public Patient get(int key) {
        Entry e = buckets[indexFor(key, buckets.length)];
        while (e != null) {
            if (e.key == key) {
                return e.value;
            }
            e = e.next;
        }
        return null;
    }

    // Returns true if a patient with this id exists.
    public boolean contains(int key) {
        return get(key) != null;
    }

    // Adds a new patient. The caller must check contains() first (ADMIT -> DUP),
    // so this method assumes the id is not in the table yet.
    // Amortized O(1).
    public void put(int key, Patient value) {
        if (size + 1 > buckets.length * MAX_LOAD_FACTOR) {
            resize();
        }
        int index = indexFor(key, buckets.length);
        // Insert at the head of the chain: O(1).
        buckets[index] = new Entry(key, value, buckets[index]);
        size++;
    }

    public int size() {
        return size;
    }

    // Doubles the number of buckets and moves every entry to its new bucket.
    // O(n), but it happens rarely, so the cost per put stays O(1) on average.
    private void resize() {
        Entry[] newBuckets = new Entry[buckets.length * 2];
        for (int i = 0; i < buckets.length; i++) {
            Entry e = buckets[i];
            while (e != null) {
                Entry next = e.next;                         // remember the rest of the old chain
                int index = indexFor(e.key, newBuckets.length);
                e.next = newBuckets[index];                  // move e to the head of its new chain
                newBuckets[index] = e;
                e = next;
            }
        }
        buckets = newBuckets;
    }
}
