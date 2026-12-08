// Singly linked list of the treated patients, in the order they were treated.
// head = first treated, tail = last treated. Keeping the tail makes add O(1).
public class TreatmentLog {

    // One element of the list.
    static class Node {
        final Patient patient;
        Node next;

        Node(Patient patient) {
            this.patient = patient;
        }
    }

    Node head; // LOG starts reading here
    private Node tail;

    // Adds a treated patient at the end. O(1).
    public void add(Patient patient) {
        Node node = new Node(patient);
        if (head == null) {
            head = node;       // the list was empty
        } else {
            tail.next = node;  // link after the old last node
        }
        tail = node;
    }
}
