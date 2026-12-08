import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    // Every patient ever admitted, by id (Rozerin). ADMIT puts new patients here;
    // STATUS and RAISE look them up. Patients are never removed.
    static HashTable patients = new HashTable();

    // Patients who are still waiting, ordered by who is treated next.
    static MaxHeap waiting = new MaxHeap();

    // Number of successful ADMIT commands so far. DUP does not increase it.
    static int admissionCount = 0;

    // Treated patients in treatment order. NEXT adds here, LOG reads it.
    static TreatmentLog treatmentLog = new TreatmentLog();

    // Last REPORT line, reused while the waiting list stays the same.
    // null = the list changed, so REPORT must sort again.
    static String lastReport = null;

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder out = new StringBuilder();

        int n = Integer.parseInt(in.readLine().trim());

        for (int i = 0; i < n; i++) {
            String[] parts = in.readLine().trim().split(" ");
            out.append(execute(parts)).append('\n');

            // Printing in large blocks is much faster than printing line by line.
            if (out.length() > 65536) {
                System.out.print(out);
                out.setLength(0);
            }
        }

        System.out.print(out);
    }

    // Runs one command and returns its single output line.
    private static String execute(String[] parts) {
        switch (parts[0]) {
            case "ADMIT":
                return admit(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            case "NEXT":
                return next();
            case "STATUS":
                return status(Integer.parseInt(parts[1]));
            case "RAISE":
                return raise(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            case "LOG":
                return log();
            case "REPORT":
                return report();
            default:
                return "";
        }
    }

    // ADMIT id p (Cavit): OK or DUP. O(log n).
    private static String admit(int id, int priority) {
        if (patients.contains(id)) {
            return "DUP"; // admitted before, even if already treated
        }
        admissionCount++;
        Patient patient = new Patient(id, priority, admissionCount);
        patients.put(id, patient); // for STATUS and RAISE
        waiting.insert(patient);   // for NEXT and REPORT
        lastReport = null;         // the waiting list changed
        return "OK";
    }

    // NEXT (Cavit): TREATED id or EMPTY. O(log n).
    private static String next() {
        Patient patient = waiting.removeFirst();
        if (patient == null) {
            return "EMPTY"; // nobody is waiting
        }
        patient.treated = true;      // STATUS now answers TREATED
        treatmentLog.add(patient);   // for LOG
        lastReport = null;           // the waiting list changed
        return "TREATED " + patient.id;
    }

    // STATUS id (Rozerin): WAITING, TREATED or NOTFOUND. Average O(1).
    private static String status(int id) {
        Patient p = patients.get(id);
        if (p == null) {
            return "NOTFOUND"; // this id was never admitted
        }
        return p.treated ? "TREATED" : "WAITING";
    }

    // RAISE id p (Rozerin): OK, NOTWAITING or NOCHANGE. O(log n).
    private static String raise(int id, int priority) {
        Patient p = patients.get(id);               // average O(1)
        if (p == null || p.treated) {
            return "NOTWAITING";                    // unknown or already treated
        }
        if (priority <= p.priority) {
            return "NOCHANGE";                      // not higher than the current priority
        }
        p.priority = priority;                      // admission number stays the same
        // A higher priority can only move the patient closer to the root,
        // so moving up from its current heap position is enough.
        waiting.moveUp(p.heapIndex);                // O(log n)
        lastReport = null;                          // the waiting list changed
        return "OK";
    }

    // LOG (Rozerin): treated ids in treatment order, or NONE. O(k), k = treated patients.
    // Only reads the linked list; it does not change it.
    private static String log() {
        TreatmentLog.Node node = treatmentLog.head;
        if (node == null) {
            return "NONE"; // nobody has been treated yet
        }
        StringBuilder sb = new StringBuilder();
        sb.append(node.patient.id);
        node = node.next;
        while (node != null) {
            sb.append(' ').append(node.patient.id); // one space between ids, none at the end
            node = node.next;
        }
        return sb.toString();
    }

    // REPORT (Cavit): id:priority pairs in treatment order, or NONE.
    // O(n log n) after a change; the saved line is reused if nothing changed.
    private static String report() {
        if (waiting.size() == 0) {
            return "NONE";
        }
        if (lastReport != null) {
            return lastReport;
        }
        Patient[] list = waiting.copy(); // the heap itself must not change
        MergeSort.sort(list);

        StringBuilder line = new StringBuilder();
        for (int i = 0; i < list.length; i++) {
            if (i > 0) {
                line.append(' '); // one space between pairs, none at the end
            }
            line.append(list[i].id).append(':').append(list[i].priority);
        }
        lastReport = line.toString();
        return lastReport;
    }
}
