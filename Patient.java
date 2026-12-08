// One patient. The same object is shared by the heap, the hash table and the log,
// so a change made through one of them is visible in the others.
public class Patient {
    final int id;
    final int admissionNumber;
    int priority;
    boolean treated;   // false = WAITING, true = TREATED
    int heapIndex;     // position in the heap array, -1 = not in the heap

    Patient(int id, int priority, int admissionNumber) {
        this.id = id;
        this.priority = priority;
        this.admissionNumber = admissionNumber;
        this.treated = false;
        this.heapIndex = -1;
    }

    // Treatment order: higher priority first, then smaller admission number.
    // The id is never used to break a tie.
    boolean comesBefore(Patient other) {
        if (priority != other.priority) {
            return priority > other.priority;
        }
        return admissionNumber < other.admissionNumber;
    }
}
