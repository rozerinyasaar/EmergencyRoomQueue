# Emergency Room Queue

Term project for a Data Structures course: a Java console program that manages the waiting list of an emergency room. The patient with the highest priority is treated first. Patients with the same priority are treated in the order they were admitted.

Team: [cavitcankey](https://github.com/cavitcankey) and [rozerinyasaar](https://github.com/rozerinyasaar)

## Commands

The first input line is the number of commands. Each following line is one command, and every command prints exactly one line.

| Command | What it does | Output |
|---|---|---|
| `ADMIT id p` | Adds a patient with priority `p` | `OK` or `DUP` |
| `NEXT` | Treats the next patient | `TREATED id` or `EMPTY` |
| `STATUS id` | Shows the state of a patient | `WAITING`, `TREATED` or `NOTFOUND` |
| `RAISE id p` | Raises the priority of a waiting patient | `OK`, `NOTWAITING` or `NOCHANGE` |
| `LOG` | Lists treated patients in order | ids, or `NONE` |
| `REPORT` | Lists waiting patients in treatment order | `id:priority` pairs, or `NONE` |

## Data structures

All of them are written by hand. No `java.util` collections or library sorting are used.

| Structure | File | Used for |
|---|---|---|
| Binary heap (array based) | `MaxHeap.java` | Waiting patients |
| Hash table (separate chaining) | `HashTable.java` | Finding any admitted patient by id |
| Singly linked list | `TreatmentLog.java` | Treated patients in order |
| Merge sort | `MergeSort.java` | `REPORT` |

## Compile and run

```bash
javac *.java && java Main < in.txt
```

In Windows PowerShell:

```powershell
javac *.java; cmd /c "java Main < in.txt"
```

Example `in.txt`:

```
8
ADMIT 7 2
ADMIT 9 5
ADMIT 4 5
RAISE 7 5
REPORT
NEXT
STATUS 7
LOG
```

Output:

```
OK
OK
OK
OK
7:5 9:5 4:5
TREATED 7
TREATED
7
```

## Tests

Each `.in` file in `tests/` has a matching `.out` file with the expected output. After compiling, run in Git Bash, Linux or macOS:

```bash
for t in tests/*.in; do java Main < "$t" | diff - "${t%.in}.out" > /dev/null && echo "PASS $t" || echo "FAIL $t"; done
```
