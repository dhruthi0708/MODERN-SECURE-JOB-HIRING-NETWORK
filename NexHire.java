import java.util.*;

// ══════════════════════════════════════════════════════════════════════════
//  NexHire — Console Job Portal
//  Mirrors the NexHire web application (app.js / index.html / style.css)
//
//  CO1 : Asymptotic analysis (Big-O, Ω, Θ), recurrence relations,
//        searching (linear, binary) and sorting algorithms
//        (bubble, selection, insertion, merge, quick)
//  CO2 : Abstract Data Types using arrays and linked lists —
//        singly linked list, doubly linked list, circular linked list;
//        operations: insert, delete, search, traverse, reverse, cycle detect
//  CO3 : Stacks, queues, circular queues, deques,
//        heaps and priority queues
//  CO4 : Hash tables (chaining + open addressing),
//        Java Collections (List, Queue, Deque, Map)
//  CO5 : Practical applications of linear data structures
//  CO6 : Integrated programs and applications in DS
// ══════════════════════════════════════════════════════════════════════════

public class NexHire {

    static Scanner sc = new Scanner(System.in);

    // ──────────────────────────────────────────────────────────────────────
    // User  —  one record in the user registry
    //
    // CO2 : This class is the node of a doubly linked list.
    //       Each User holds a 'prev' and 'next' pointer so the registry
    //       can be traversed forward and backward, and nodes can be deleted
    //       in O(1) once the pointer is known.
    // ──────────────────────────────────────────────────────────────────────
    static class User {
        String email, password, role, name;
        String type, qualification, experience, company, position;
        List<String> skills = new ArrayList<>();
        boolean resumeUploaded = false;
        String  resumeFile     = null;

        // CO2 : doubly linked list pointers
        User prev, next;

        User(String email, String password, String role, String name) {
            this.email    = email;
            this.password = password;
            this.role     = role;
            this.name     = name;
        }

        @Override
        public String toString() {
            return "[" + role.toUpperCase() + "] " + name + " <" + email + ">";
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // UserRegistry  —  doubly linked list that stores all registered users
    //
    // CO2 : Implements the doubly linked list ADT.
    //       Operations provided: insert (at tail, O(1) with tail pointer),
    //       search by email (linear traversal O(n)), delete (pointer
    //       adjustment O(1) once node is found), traverse forward, traverse
    //       reverse using the tail pointer.
    // ──────────────────────────────────────────────────────────────────────
    static class UserRegistry {
        User head = null, tail = null;
        int size = 0;

        // CO2 : insert at tail — O(1) because we keep a tail pointer
        void add(User u) {
            if (head == null) {
                head = tail = u;
            } else {
                tail.next = u;
                u.prev    = tail;
                tail      = u;
            }
            size++;
        }

        // CO2 : linear search O(n) — traverse forward until email matches
        User findByEmail(String email) {
            User cur = head;
            while (cur != null) {
                if (cur.email.equalsIgnoreCase(email)) return cur;
                cur = cur.next;
            }
            return null;
        }

        // CO2 : delete a node — re-link prev/next neighbours, O(1) pointer work
        boolean remove(String email) {
            User cur = findByEmail(email);
            if (cur == null) return false;
            if (cur.prev != null) cur.prev.next = cur.next; else head = cur.next;
            if (cur.next != null) cur.next.prev = cur.prev; else tail = cur.prev;
            cur.prev = cur.next = null;
            size--;
            return true;
        }

        // CO2 : forward traversal — follow next pointers from head to tail
        void printForward() {
            User cur = head;
            System.out.println("  --- All Registered Users ---");
            while (cur != null) { System.out.println("  " + cur); cur = cur.next; }
        }

        // CO2 : reverse traversal — follow prev pointers from tail to head
        void printReverse() {
            User cur = tail;
            System.out.println("  --- Users (Reverse Order) ---");
            while (cur != null) { System.out.println("  " + cur); cur = cur.prev; }
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // Job  —  one job posting; also the node of the job board linked list
    //
    // CO2 : This class is the node of a singly linked list (JobBoard).
    //       Only a 'next' pointer is needed because job browsing is always
    //       done front-to-back.
    // ──────────────────────────────────────────────────────────────────────
    static class Job {
        static int counter = 1;
        String id, title, company, postedBy, category,
               type, exp, location, salary, desc, reqs, posted;
        List<String> applicants = new ArrayList<>();

        // CO2 : singly linked list pointer
        Job next;

        Job(String title, String company, String postedBy, String category,
            String type, String exp, String location, String salary,
            String desc, String reqs) {
            this.id       = "J" + (counter++);
            this.title    = title;   this.company  = company;
            this.postedBy = postedBy; this.category = category;
            this.type     = type;    this.exp       = exp;
            this.location = location; this.salary   = salary;
            this.desc     = desc;    this.reqs      = reqs;
            this.posted   = new Date().toString();
        }

        void print() {
            System.out.printf("  %-5s %-38s %-25s %-13s %s%n",
                id, title, company, category, salary);
        }

        void printDetail() {
            System.out.println("  Job ID   : " + id);
            System.out.println("  Title    : " + title);
            System.out.println("  Company  : " + company);
            System.out.println("  Category : " + category + "  |  Type: " + type);
            System.out.println("  Exp Req  : " + exp    + "  |  Location: " + location);
            System.out.println("  Salary   : " + salary);
            System.out.println("  Posted   : " + posted);
            System.out.println("  About    : " + desc);
            System.out.println("  Requires : " + reqs);
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // JobBoard  —  singly linked list of all live job postings
    //
    // CO2 : Implements the singly linked list ADT for job listings.
    //       insertFront is O(1) — new jobs always go to the top of the feed
    //       exactly like the web app's DATA.jobs.unshift(newJob).
    //       deleteById scans the list, adjusting the previous node's next
    //       pointer (O(n) search, O(1) pointer fix).
    //       hasCycle uses Floyd's two-pointer (slow/fast) algorithm to verify
    //       list integrity — O(n) time, O(1) space.
    //       toArray / fromArray let us hand the list off to sorting routines
    //       (CO1) and rebuild it from the sorted result.
    // ──────────────────────────────────────────────────────────────────────
    static class JobBoard {
        Job head = null;
        int size = 0;

        // CO2 : insert at front — O(1), mirrors web app's array.unshift()
        void insertFront(Job j) { j.next = head; head = j; size++; }

        // CO2 : append at tail — O(n), used only during seed data load
        void insertEnd(Job j) {
            if (head == null) { head = j; size++; return; }
            Job cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = j; size++;
        }

        // CO2 : linear search by id — O(n)
        Job findById(String id) {
            Job cur = head;
            while (cur != null) { if (cur.id.equals(id)) return cur; cur = cur.next; }
            return null;
        }

        // CO2 : delete by id — O(n) to locate, O(1) to unlink
        boolean deleteById(String id) {
            if (head == null) return false;
            if (head.id.equals(id)) { head = head.next; size--; return true; }
            Job cur = head;
            while (cur.next != null) {
                if (cur.next.id.equals(id)) { cur.next = cur.next.next; size--; return true; }
                cur = cur.next;
            }
            return false;
        }

        // CO2 : forward traversal — print every node
        void browse() {
            if (head == null) { System.out.println("  No jobs available at the moment."); return; }
            System.out.println("  -----------------------------------------------------------------------");
            System.out.printf("  %-5s %-38s %-25s %-13s %s%n","ID","Title","Company","Category","Salary");
            System.out.println("  -----------------------------------------------------------------------");
            Job cur = head;
            while (cur != null) { cur.print(); cur = cur.next; }
            System.out.println("  -----------------------------------------------------------------------");
        }

        // CO2 : convert list to array so sorting algorithms (CO1) can be applied
        Job[] toArray() {
            Job[] arr = new Job[size]; Job cur = head; int i = 0;
            while (cur != null) { arr[i++] = cur; cur = cur.next; }
            return arr;
        }

        // CO2 : rebuild list from an already-sorted array
        void fromSortedArray(Job[] arr) {
            head = null; size = 0;
            for (int i = arr.length - 1; i >= 0; i--) { arr[i].next = null; insertFront(arr[i]); }
        }

        // CO2 : Floyd's cycle-detection — O(n) time, O(1) space
        //       Used to verify the list has not been corrupted
        boolean hasCycle() {
            Job slow = head, fast = head;
            while (fast != null && fast.next != null) {
                slow = slow.next; fast = fast.next.next;
                if (slow == fast) return true;
            }
            return false;
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // Application  —  one job application; node of the circular linked list
    //
    // CO2 : Node for the circular singly linked list that stores the
    //       application pipeline.  The circular structure lets a recruiter's
    //       review loop back to the beginning without extra bookkeeping,
    //       mirroring the revolving review workflow in the web app.
    // ──────────────────────────────────────────────────────────────────────
    static class Application {
        String jobId, seekerEmail, seekerName, date, status, resumeFile;
        Application next; // CO2 : circular pointer

        Application(String jobId, String seekerEmail, String seekerName, String resumeFile) {
            this.jobId       = jobId;
            this.seekerEmail = seekerEmail;
            this.seekerName  = seekerName;
            this.resumeFile  = resumeFile;
            this.status      = "Applied";
            this.date        = java.time.LocalDate.now().toString();
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // ApplicationPipeline  —  circular singly linked list of applications
    //
    // CO2 : Implements the circular linked list ADT.
    //       insert always adds at the tail while keeping tail.next = head
    //       so the list stays circular.
    //       getAll walks exactly 'size' steps from the head to avoid an
    //       infinite loop — a necessary guard for circular structures.
    // ──────────────────────────────────────────────────────────────────────
    static class ApplicationPipeline {
        Application tail = null; // tail.next == head
        int size = 0;

        // CO2 : insert at end of circular list — O(1) with tail pointer
        void add(Application a) {
            if (tail == null) { tail = a; a.next = a; }
            else { a.next = tail.next; tail.next = a; tail = a; }
            size++;
        }

        // CO2 : traverse circular list — walk exactly 'size' steps from head
        List<Application> getAll() {
            List<Application> list = new ArrayList<>();
            if (tail == null) return list;
            Application cur = tail.next; // head
            for (int i = 0; i < size; i++) { list.add(cur); cur = cur.next; }
            return list;
        }

        List<Application> bySeeker(String email) {
            List<Application> r = new ArrayList<>();
            for (Application a : getAll()) if (a.seekerEmail.equals(email)) r.add(a);
            return r;
        }

        List<Application> byJobIds(Set<String> ids) {
            List<Application> r = new ArrayList<>();
            for (Application a : getAll()) if (ids.contains(a.jobId)) r.add(a);
            return r;
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // NavigationHistory  —  tracks which screens the user has visited
    //
    // CO3 : Custom stack implemented on a fixed-size array.
    //       LIFO behaviour: push when entering a screen, pop to go back.
    //       Mirrors the browser's own back-navigation that the web app
    //       relies on via window.scrollTo / page transitions.
    //       push / pop / peek are all O(1).
    // ──────────────────────────────────────────────────────────────────────
    static class NavigationHistory {
        private final String[] data = new String[64];
        private int top = -1;

        // CO3 : push — O(1)
        void push(String screen) { if (top < 63) data[++top] = screen; }

        // CO3 : pop — O(1)
        String pop() { return top >= 0 ? data[top--] : null; }

        // CO3 : peek — O(1), no removal
        String peek() { return top >= 0 ? data[top] : null; }

        boolean isEmpty() { return top == -1; }
    }

    // ──────────────────────────────────────────────────────────────────────
    // ReviewQueue  —  pending applications waiting for recruiter action
    //
    // CO3 : Circular queue implemented on a fixed-size array.
    //       Front and rear indices wrap around using the modulo operator so
    //       the array space is reused — no shifting needed.
    //       enqueue (rear) and dequeue (front) are both O(1).
    //       Models the recruiter's "Applications" tab in the web app where
    //       new submissions queue up for review.
    // ──────────────────────────────────────────────────────────────────────
    static class ReviewQueue {
        private final Application[] data;
        private int front = 0, rear = -1, count = 0;
        private final int capacity;

        ReviewQueue(int cap) { capacity = cap; data = new Application[cap]; }

        // CO3 : enqueue — O(1) with circular wrap-around
        boolean enqueue(Application a) {
            if (count == capacity) return false;
            rear = (rear + 1) % capacity;
            data[rear] = a; count++;
            return true;
        }

        // CO3 : dequeue — O(1) with circular wrap-around
        Application dequeue() {
            if (count == 0) return null;
            Application a = data[front];
            front = (front + 1) % capacity; count--;
            return a;
        }

        // CO3 : peek front without removing — O(1)
        Application peek() { return count > 0 ? data[front] : null; }

        boolean isEmpty() { return count == 0; }
        int size()        { return count; }

        void print() {
            if (count == 0) { System.out.println("  Queue is empty."); return; }
            for (int i = 0; i < count; i++) {
                Application a = data[(front + i) % capacity];
                System.out.printf("  [%d] %-20s applied for Job %-5s | %s%n",
                    i + 1, a.seekerName, a.jobId, a.status);
            }
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // NotificationCenter  —  real-time alerts for recruiters and seekers
    //
    // CO3 : Deque (double-ended queue) backed by Java's ArrayDeque.
    //       Urgent notifications are pushed to the front; routine ones go
    //       to the rear.  Reading always consumes from the front (FIFO for
    //       normal messages, priority for urgent ones).
    //       All operations are O(1).
    //       Mirrors the toast / alert system visible throughout the web app.
    // ──────────────────────────────────────────────────────────────────────
    static class NotificationCenter {
        // CO3 : Java ArrayDeque — implements Deque interface from Collections
        private final ArrayDeque<String> deque = new ArrayDeque<>();

        // CO3 : addLast — normal notification, O(1)
        void push(String msg) { deque.addLast(msg); }

        // CO3 : addFirst — urgent notification jumps to front, O(1)
        void pushUrgent(String msg) { deque.addFirst("[URGENT] " + msg); }

        // CO3 : pollFirst — read next notification, O(1)
        String readNext() { return deque.isEmpty() ? null : deque.pollFirst(); }

        int size() { return deque.size(); }

        void print() {
            if (deque.isEmpty()) { System.out.println("  No notifications."); return; }
            int i = 1;
            for (String n : deque) System.out.println("  [" + i++ + "] " + n);
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // JobPriorityFeed  —  surfaces highest-paying jobs first
    //
    // CO3 : Custom max-heap (binary heap) built on an array.
    //       insert sifts up — O(log n).
    //       extractTop sifts down — O(log n).
    //       The heap property ensures the top-paying job is always at
    //       index 0, giving O(1) peek.
    //       Models the recruiter/seeker "featured listings" concept.
    //       Salary string length is used as a simple priority key
    //       (longer salary strings like "₹18–25 LPA" sort above shorter ones
    //       like "₹7–12 LPA").
    // ──────────────────────────────────────────────────────────────────────
    static class JobPriorityFeed {
        private Job[] heap;
        private int size, cap;

        JobPriorityFeed(int cap) { this.cap = cap; heap = new Job[cap]; }

        // CO3 : insert into max-heap — O(log n) sift-up
        void insert(Job j) {
            if (size == cap) return;
            heap[size] = j;
            int i = size++;
            while (i > 0) {
                int p = (i - 1) / 2;
                if (heap[p].salary.length() < heap[i].salary.length()) {
                    Job tmp = heap[p]; heap[p] = heap[i]; heap[i] = tmp; i = p;
                } else break;
            }
        }

        // CO3 : extract maximum — O(log n) sift-down (heapify)
        Job extractTop() {
            if (size == 0) return null;
            Job top = heap[0]; heap[0] = heap[--size];
            int i = 0;
            while (true) {
                int l = 2*i+1, r = 2*i+2, max = i;
                if (l < size && heap[l].salary.length() > heap[max].salary.length()) max = l;
                if (r < size && heap[r].salary.length() > heap[max].salary.length()) max = r;
                if (max == i) break;
                Job tmp = heap[i]; heap[i] = heap[max]; heap[max] = tmp; i = max;
            }
            return top;
        }

        boolean isEmpty() { return size == 0; }
    }

    // ──────────────────────────────────────────────────────────────────────
    // SessionCache  —  fast user lookup by email (login)
    //
    // CO4 : Hash table with separate chaining (each bucket is a linked
    //       list).  Collisions are handled by appending to the chain.
    //       Hash function: polynomial rolling hash mod BUCKETS.
    //       Average-case O(1) insert and lookup; worst-case O(n) when all
    //       keys collide (unlikely with a good hash).
    //       Used to authenticate users in handleLogin() — mirrors the web
    //       app's DATA.users.find(u => u.email === email).
    // ──────────────────────────────────────────────────────────────────────
    static class SessionCache {
        private static final int BUCKETS = 16;

        // CO4 : each bucket is a LinkedList — chaining for collision resolution
        @SuppressWarnings("unchecked")
        private final LinkedList<User>[] table = new LinkedList[BUCKETS];

        SessionCache() {
            for (int i = 0; i < BUCKETS; i++) table[i] = new LinkedList<>();
        }

        // CO4 : polynomial rolling hash — distributes keys evenly
        private int hash(String key) {
            int h = 0;
            for (char c : key.toCharArray()) h = (h * 31 + c) % BUCKETS;
            return Math.abs(h);
        }

        // CO4 : insert (or update) — O(1) average
        void put(User u) {
            int idx = hash(u.email);
            table[idx].removeIf(x -> x.email.equalsIgnoreCase(u.email));
            table[idx].add(u);
        }

        // CO4 : lookup — O(1) average; chain walk only on collision
        User get(String email) {
            for (User u : table[hash(email)])
                if (u.email.equalsIgnoreCase(email)) return u;
            return null;
        }

        // CO4 : remove from chain — O(chain length)
        void remove(String email) { table[hash(email)].removeIf(u -> u.email.equalsIgnoreCase(email)); }

        // Shows how keys are distributed across buckets (load analysis)
        void printLoad() {
            System.out.println("  --- Login Cache Bucket Distribution ---");
            for (int i = 0; i < BUCKETS; i++)
                if (!table[i].isEmpty())
                    System.out.printf("  Bucket[%2d] : %d user(s)%n", i, table[i].size());
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // JobIndex  —  O(1) average job lookup by ID
    //
    // CO4 : Hash table with open addressing (linear probing).
    //       On collision the probe sequence is index, index+1, index+2, …
    //       (mod SIZE) until an empty slot is found.
    //       Deleted slots are marked with a tombstone so later probes are
    //       not short-circuited (lazy deletion).
    //       Used in applyToJob() to avoid scanning the whole linked list
    //       when we already know the job ID.
    // ──────────────────────────────────────────────────────────────────────
    static class JobIndex {
        private static final int SIZE = 64;
        private final String[]  keys     = new String[SIZE];
        private final Job[]     vals     = new Job[SIZE];
        private final boolean[] deleted  = new boolean[SIZE];

        // CO4 : simple modular hash
        private int hash(String key) {
            int h = 0;
            for (char c : key.toCharArray()) h = (h * 37 + c) % SIZE;
            return Math.abs(h);
        }

        // CO4 : insert with linear probing — O(1) average
        void put(String key, Job job) {
            int idx = hash(key);
            while (keys[idx] != null && !deleted[idx] && !keys[idx].equals(key))
                idx = (idx + 1) % SIZE;
            keys[idx] = key; vals[idx] = job; deleted[idx] = false;
        }

        // CO4 : lookup with linear probing — O(1) average
        Job get(String key) {
            int idx = hash(key);
            while (keys[idx] != null) {
                if (!deleted[idx] && keys[idx].equals(key)) return vals[idx];
                idx = (idx + 1) % SIZE;
            }
            return null;
        }

        // CO4 : lazy deletion — mark slot as tombstone
        void remove(String key) {
            int idx = hash(key);
            while (keys[idx] != null) {
                if (!deleted[idx] && keys[idx].equals(key)) { deleted[idx] = true; return; }
                idx = (idx + 1) % SIZE;
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SORTING  (CO1)
    //  All five classical algorithms operate on a Job[] array extracted
    //  from the singly linked list (CO2 toArray / fromSortedArray).
    //  Time complexities are shown as Big-O, Ω, Θ in the comments.
    // ══════════════════════════════════════════════════════════════════════

    // CO1 : Bubble Sort — O(n²) worst/avg, Ω(n) best (already sorted)
    //       Stable.  Compares adjacent pairs and swaps if out of order.
    //       Sorts jobs alphabetically by title.
    static void bubbleSort(Job[] a) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++)
            for (int j = 0; j < n - i - 1; j++)
                if (a[j].title.compareTo(a[j+1].title) > 0) {
                    Job t = a[j]; a[j] = a[j+1]; a[j+1] = t;
                }
    }

    // CO1 : Selection Sort — Θ(n²) always (no early exit)
    //       Finds the minimum in the unsorted portion, places it at front.
    //       Sorts jobs by company name.
    static void selectionSort(Job[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int m = i;
            for (int j = i+1; j < a.length; j++)
                if (a[j].company.compareTo(a[m].company) < 0) m = j;
            Job t = a[i]; a[i] = a[m]; a[m] = t;
        }
    }

    // CO1 : Insertion Sort — O(n²) worst, Ω(n) best (nearly sorted data)
    //       Builds a sorted prefix by inserting each element in place.
    //       Sorts jobs by category.
    static void insertionSort(Job[] a) {
        for (int i = 1; i < a.length; i++) {
            Job key = a[i]; int j = i - 1;
            while (j >= 0 && a[j].category.compareTo(key.category) > 0) { a[j+1] = a[j]; j--; }
            a[j+1] = key;
        }
    }

    // CO1 : Merge Sort — Θ(n log n) all cases.  Stable.
    //       Recurrence: T(n) = 2T(n/2) + Θ(n)  →  Θ(n log n) by Master Theorem.
    //       Divide-and-conquer; extra O(n) space for merge step.
    //       Sorts jobs by salary (descending — higher salary first).
    static void mergeSort(Job[] a, int l, int r) {
        if (l >= r) return;
        int m = (l + r) / 2;
        mergeSort(a, l, m); mergeSort(a, m+1, r);
        merge(a, l, m, r);
    }

    static void merge(Job[] a, int l, int m, int r) {
        Job[] L = Arrays.copyOfRange(a, l, m+1);
        Job[] R = Arrays.copyOfRange(a, m+1, r+1);
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length)
            // descending by salary length as a heuristic for higher salary
            a[k++] = (L[i].salary.length() >= R[j].salary.length()) ? L[i++] : R[j++];
        while (i < L.length)  a[k++] = L[i++];
        while (j < R.length)  a[k++] = R[j++];
    }

    // CO1 : Quick Sort — O(n log n) average, O(n²) worst (bad pivot).
    //       Recurrence (average): T(n) = T(k) + T(n-k-1) + Θ(n).
    //       In-place, not stable.  Last element used as pivot.
    //       Sorts jobs by job type (Full-time, Remote, Internship …).
    static void quickSort(Job[] a, int lo, int hi) {
        if (lo < hi) {
            int p = partition(a, lo, hi);
            quickSort(a, lo, p-1); quickSort(a, p+1, hi);
        }
    }

    static int partition(Job[] a, int lo, int hi) {
        String pivot = a[hi].type; int i = lo - 1;
        for (int j = lo; j < hi; j++)
            if (a[j].type.compareTo(pivot) <= 0) { i++; Job t = a[i]; a[i] = a[j]; a[j] = t; }
        Job t = a[i+1]; a[i+1] = a[hi]; a[hi] = t;
        return i+1;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SEARCHING  (CO1)
    // ══════════════════════════════════════════════════════════════════════

    // CO1 : Linear Search — O(n) worst case, Ω(1) best.
    //       Scans every element; works on unsorted data.
    //       Mirrors the web app's filterJobs() which checks every job
    //       against the search input.
    static List<Job> linearSearch(Job[] arr, String keyword) {
        List<Job> out = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Job j : arr)
            if (j.title.toLowerCase().contains(kw)
             || j.company.toLowerCase().contains(kw)
             || j.category.toLowerCase().contains(kw)
             || j.desc.toLowerCase().contains(kw)) out.add(j);
        return out;
    }

    // CO1 : Binary Search — O(log n). Array must be sorted by title first.
    //       Each step halves the search space; much faster than linear for
    //       large datasets.  Returns index or -1 if not found.
    static int binarySearch(Job[] sorted, String title) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int cmp = sorted[mid].title.compareToIgnoreCase(title);
            if (cmp == 0) return mid;
            else if (cmp < 0) lo = mid + 1;
            else              hi = mid - 1;
        }
        return -1;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  GLOBAL STORE
    //  Mirrors the DATA object in app.js
    // ══════════════════════════════════════════════════════════════════════

    // CO2 : doubly linked list — user registry
    static final UserRegistry      users         = new UserRegistry();
    // CO2 : singly linked list — job board
    static final JobBoard          jobs          = new JobBoard();
    // CO2 : circular linked list — application pipeline
    static final ApplicationPipeline applications = new ApplicationPipeline();
    // CO3 : stack — navigation history
    static final NavigationHistory nav           = new NavigationHistory();
    // CO3 : circular queue — review pipeline
    static final ReviewQueue       reviewQueue   = new ReviewQueue(100);
    // CO3 : deque — notifications
    static final NotificationCenter notifications = new NotificationCenter();
    // CO4 : hash table chaining — login session cache
    static final SessionCache      sessionCache  = new SessionCache();
    // CO4 : hash table open addressing — job lookup index
    static final JobIndex          jobIndex      = new JobIndex();

    static User currentUser = null;

    // ══════════════════════════════════════════════════════════════════════
    //  SEED DATA  (mirrors DATA.users and DATA.jobs in app.js)
    // ══════════════════════════════════════════════════════════════════════
    static void seed() {
        // --- Recruiters ---
        User alice   = new User("alice@gmail.com",   "recrut@123", "recruiter", "Alice");
        alice.company = "TechNova Solutions";    alice.position = "HR Director";

        User shamika = new User("shamika@gmail.com", "recrut@123", "recruiter", "Shamika");
        shamika.company = "InnovateSoft Pvt. Ltd"; shamika.position = "Talent Acquisition Lead";

        // --- Seekers ---
        User chandana = new User("chandana@gmail.com", "hd@123", "seeker", "Chandana");
        chandana.type = "professional"; chandana.qualification = "B.Tech Computer Science";
        chandana.experience = "2 years";
        chandana.skills = new ArrayList<>(Arrays.asList("React.js","JavaScript","UI/UX","CSS3","Node.js"));

        User mehanaz  = new User("mehanaz@gmail.com",  "hd@123", "seeker", "Mehanaz");
        mehanaz.type = "college"; mehanaz.qualification = "M.Sc Data Science";
        mehanaz.experience = "Fresher";
        mehanaz.skills = new ArrayList<>(Arrays.asList("Python","Data Analysis","Machine Learning","SQL","TensorFlow"));

        User kishore  = new User("kishore@gmail.com",  "hd@123", "seeker", "Kishore");
        kishore.type = "professional"; kishore.qualification = "B.E Information Technology";
        kishore.experience = "3 years";
        kishore.skills = new ArrayList<>(Arrays.asList("Java","Spring Boot","AWS","Docker","Microservices"));

        // CO2 : insert all users into doubly linked list
        users.add(alice); users.add(shamika);
        users.add(chandana); users.add(mehanaz); users.add(kishore);

        // CO4 : cache every user in hash table for O(1) login lookup
        sessionCache.put(alice);   sessionCache.put(shamika);
        sessionCache.put(chandana); sessionCache.put(mehanaz); sessionCache.put(kishore);

        // --- Jobs (same 10 from app.js) ---
        String[][] jd = {
            {"Senior Frontend Developer","TechNova Solutions","alice@gmail.com","Engineering","Full-time","3-5 years","Hyderabad, India","₹18-25 LPA",
             "Architect scalable web applications for millions of users.","React.js, TypeScript, Redux, 3+ years."},
            {"Data Scientist","TechNova Solutions","alice@gmail.com","Data","Full-time","1-3 years","Hyderabad, India","₹12-18 LPA",
             "Build ML models that drive business decisions.","Python, TensorFlow, scikit-learn, SQL."},
            {"Backend Java Engineer","InnovateSoft Pvt. Ltd","shamika@gmail.com","Engineering","Full-time","3-5 years","Bengaluru, India","₹15-22 LPA",
             "Build high-performance microservices using Java Spring Boot.","Java, Spring Boot, Docker, AWS, MySQL."},
            {"UI/UX Designer","InnovateSoft Pvt. Ltd","shamika@gmail.com","Design","Full-time","1-3 years","Remote","₹8-14 LPA",
             "Design intuitive experiences for web and mobile.","Figma, Adobe XD, HTML/CSS."},
            {"Machine Learning Intern","TechNova Solutions","alice@gmail.com","Data","Internship","Fresher","Hyderabad, India","₹20,000/month",
             "Work on real-world AI projects.","Python, ML basics, linear algebra."},
            {"Digital Marketing Manager","InnovateSoft Pvt. Ltd","shamika@gmail.com","Marketing","Full-time","3-5 years","Mumbai, India","₹10-16 LPA",
             "Lead SEO, SEM and social media campaigns.","Google Analytics, SEO/SEM, content strategy."},
            {"DevOps Engineer","TechNova Solutions","alice@gmail.com","Engineering","Remote","3-5 years","Remote (India)","₹20-28 LPA",
             "Manage and optimise cloud infrastructure on AWS.","AWS, Terraform, Docker, Kubernetes."},
            {"Full Stack Developer","InnovateSoft Pvt. Ltd","shamika@gmail.com","Engineering","Full-time","1-3 years","Pune, India","₹10-15 LPA",
             "Build end-to-end MERN stack applications.","React.js, Node.js, Express, MongoDB."},
            {"HR Business Partner","TechNova Solutions","alice@gmail.com","HR","Full-time","5+ years","Hyderabad, India","₹14-20 LPA",
             "Drive HR strategy, talent management and culture.","MBA HR, talent acquisition, employment law."},
            {"Finance Analyst","InnovateSoft Pvt. Ltd","shamika@gmail.com","Finance","Full-time","1-3 years","Bengaluru, India","₹7-12 LPA",
             "Support budgeting, analysis and financial reporting.","Excel, Power BI, financial modelling."},
        };

        // CO2 : append each job to the singly linked list (front = newest)
        for (int i = jd.length - 1; i >= 0; i--) {
            Job j = new Job(jd[i][0],jd[i][1],jd[i][2],jd[i][3],jd[i][4],
                            jd[i][5],jd[i][6],jd[i][7],jd[i][8],jd[i][9]);
            j.posted = (i + 1) + " day(s) ago";
            jobs.insertFront(j);
            // CO4 : also register in open-addressing map for O(1) lookup by ID
            jobIndex.put(j.id, j);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════

    static void line()  { System.out.println("  " + "─".repeat(65)); }
    static void blank() { System.out.println(); }

    static void header(String title) {
        blank(); line();
        System.out.println("   " + title);
        line();
    }

    static String input(String prompt) {
        System.out.print("  " + prompt + ": ");
        return sc.nextLine().trim();
    }

    static int choose(String... options) {
        for (int i = 0; i < options.length; i++)
            System.out.printf("  [%d] %s%n", i + 1, options[i]);
        System.out.print("  > ");
        while (true) {
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= 1 && n <= options.length) return n;
            } catch (NumberFormatException ignored) {}
            System.out.print("  Enter a number (1-" + options.length + "): ");
        }
    }

    static void pause() { input("Press Enter to continue"); }

    // ══════════════════════════════════════════════════════════════════════
    //  AUTH  (mirrors handleLogin / handleSignup in app.js)
    // ══════════════════════════════════════════════════════════════════════

    static boolean login() {
        header("NexHire — Sign In");
        String email = input("Email (@gmail.com)").toLowerCase();
        String pass  = input("Password");

        if (!email.endsWith("@gmail.com")) {
            System.out.println("  Please use a Gmail address."); return false;
        }

        // CO4 : O(1) average lookup via hash table with chaining
        User u = sessionCache.get(email);
        if (u == null || !u.password.equals(pass)) {
            System.out.println("  Invalid email or password."); return false;
        }

        currentUser = u;
        // CO3 : push current screen onto the navigation stack
        nav.push("home");
        notifications.push("Welcome back, " + u.name + "!");
        System.out.println("\n  Welcome back, " + u.name + "!");
        return true;
    }

    static void signup() {
        header("NexHire — Create Account");
        int roleChoice = choose("I am looking for a job", "I am a recruiter / hiring");
        String role = roleChoice == 1 ? "seeker" : "recruiter";

        String email = input("Email (@gmail.com)").toLowerCase();
        if (!email.endsWith("@gmail.com")) { System.out.println("  Must be a Gmail address."); return; }

        // CO4 : check duplicate via hash table O(1) average
        if (sessionCache.get(email) != null) { System.out.println("  Email already registered."); return; }

        String pass = input("Password (min 6 characters)");
        if (pass.length() < 6) { System.out.println("  Password too short."); return; }
        String name = input("Full Name");

        User u = new User(email, pass, role, name);

        if (role.equals("seeker")) {
            u.type          = choose("College Student", "Working Professional") == 1 ? "college" : "professional";
            u.qualification = input("Qualification");
            u.experience    = input("Experience (e.g. Fresher, 2 years)");
            String sk       = input("Your Skills (comma-separated)");
            for (String s : sk.split(",")) if (!s.isBlank()) u.skills.add(s.trim());
        } else {
            u.company  = input("Company Name");
            u.position = input("Your Position / Designation");
        }

        // CO2 : insert new user into doubly linked list
        users.add(u);
        // CO4 : cache in hash table for fast future logins
        sessionCache.put(u);

        notifications.push("New account created: " + name);
        System.out.println("\n  Account created! You can now sign in.");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SEEKER DASHBOARD
    //  CO5 : Practical application of linear data structures —
    //        all seeker actions (browse, search, apply, track) are driven
    //        by the linked lists, queue, heap, and hash tables built above.
    // ══════════════════════════════════════════════════════════════════════
    static void seekerDashboard() {
        // CO3 : push dashboard screen onto navigation stack
        nav.push("seeker-dashboard");

        while (true) {
            header("NexHire  |  " + currentUser.name + "  |  Job Seeker Dashboard");
            int ch = choose(
                "Browse All Jobs",
                "Search Jobs by Keyword",
                "Sort & Browse Jobs",
                "Find a Specific Job",
                "View My Applications",
                "Top Jobs by Salary",
                "My Profile",
                "Notifications (" + notifications.size() + ")",
                "Sign Out"
            );

            // CO6 : each branch calls into a different DS/algorithm below
            switch (ch) {
                case 1 -> browseAllJobs();
                case 2 -> searchJobs();
                case 3 -> sortAndBrowse();
                case 4 -> findJob();
                case 5 -> myApplications();
                case 6 -> topJobsByPay();
                case 7 -> seekerProfile();
                case 8 -> readNotifications();
                case 9 -> { nav.pop(); currentUser = null; return; }
            }
        }
    }

    // CO2 : traverse the entire singly linked list — O(n)
    //       Mirrors web app's renderJobs() which renders DATA.jobs in order
    static void browseAllJobs() {
        header("Browse All Jobs");
        jobs.browse();
        blank();
        String id = input("Enter Job ID to view details (or press Enter to go back)");
        if (!id.isBlank()) jobDetail(id);
    }

    
    static void searchJobs() {
        header("Search Jobs");
        String kw = input("Keyword (title / company / category / description)");

        Job[] all = jobs.toArray();

        
        long t0 = System.nanoTime();
        List<Job> found = linearSearch(all, kw);
        long t1 = System.nanoTime();

        System.out.printf("%n  Found %d result(s) in %d µs  (searched %d jobs)%n",
            found.size(), (t1 - t0) / 1000, all.length);
        blank();

        if (found.isEmpty()) { System.out.println("  No matching jobs."); pause(); return; }

        System.out.printf("  %-5s %-38s %-25s %-13s %s%n","ID","Title","Company","Category","Salary");
        line();
        for (Job j : found) j.print();

        blank();
        String id = input("Enter Job ID to view details (or Enter to skip)");
        if (!id.isBlank()) jobDetail(id);
    }

    // CO1 : all five sorting algorithms; user picks which one to apply
    static void sortAndBrowse() {
        header("Sort Jobs");
        System.out.println("  Choose how you would like the jobs sorted:\n");
        int alg = choose(
            "Alphabetically by Title",
            "By Company Name",
            "By Category",
            "By Salary (Highest First)",
            "By Job Type"
        );

        Job[] arr  = jobs.toArray();
        String by;

        // CO1 : apply the chosen algorithm
        switch (alg) {
            case 1 -> { bubbleSort(arr);                       by = "Title (A → Z)";            } // O(n²)
            case 2 -> { selectionSort(arr);                    by = "Company (A → Z)";           } // Θ(n²)
            case 3 -> { insertionSort(arr);                    by = "Category (A → Z)";          } // O(n²) / Ω(n)
            case 4 -> { mergeSort(arr, 0, arr.length - 1);    by = "Salary (Highest First)";    } // Θ(n log n)
            default -> { quickSort(arr, 0, arr.length - 1);   by = "Job Type";                  } // O(n log n) avg
        }

        // CO2 : rebuild the singly linked list from the sorted array
        jobs.fromSortedArray(arr);

        System.out.println("\n  Jobs sorted by " + by + ":\n");
        jobs.browse();

        blank();
        String id = input("Enter Job ID to apply (or Enter to skip)");
        if (!id.isBlank()) applyToJob(id);
    }

    // CO1 : binary search — O(log n); list is first sorted by title
    static void findJob() {
        header("Find a Specific Job");
        System.out.println("  Tip: enter the exact job title for best results.");
        String title = input("Job Title");

        Job[] arr = jobs.toArray();
        // CO1 : must sort before binary search
        bubbleSort(arr);

        long t0 = System.nanoTime();
        int idx = binarySearch(arr, title);
        long t1 = System.nanoTime();

        if (idx == -1) {
            System.out.printf("%n  Job not found.  Searched %d records in O(log %d) steps, %d µs.%n",
                arr.length, arr.length, (t1 - t0) / 1000);
        } else {
            System.out.printf("%n  Found at position %d, %d µs.%n", idx, (t1 - t0) / 1000);
            arr[idx].printDetail();
            blank();
            String confirm = input("Apply for this job? (yes / no)");
            if (confirm.equalsIgnoreCase("yes")) applyToJob(arr[idx].id);
        }
        pause();
    }

    // CO4 : O(1) average job lookup via open-addressing hash table
    static void jobDetail(String id) {
        // CO4 : open addressing lookup — O(1) average
        Job j = jobIndex.get(id);
        if (j == null) { System.out.println("  Job not found."); pause(); return; }

        blank();
        j.printDetail();

        // Check already applied — CO2 : traverse circular linked list
        boolean applied = false;
        for (Application a : applications.bySeeker(currentUser.email))
            if (a.jobId.equals(id)) { applied = true; break; }

        blank();
        if (applied) {
            System.out.println("  You have already applied for this position.");
            pause();
        } else {
            int ch = choose("Apply Now", "Go Back");
            if (ch == 1) applyToJob(id);
        }
    }

    // CO2 : insert application into circular linked list
    // CO3 : enqueue into circular review queue
    static void applyToJob(String jobId) {
        // CO4 : fast lookup by job ID using open-addressing hash table
        Job j = jobIndex.get(jobId);
        if (j == null) { System.out.println("  Job ID not found."); return; }

        // CO2 : check for duplicate — traverse circular linked list
        for (Application a : applications.bySeeker(currentUser.email)) {
            if (a.jobId.equals(jobId)) { System.out.println("  You have already applied."); pause(); return; }
        }

        // Mirror web app resume-upload requirement
        if (!currentUser.resumeUploaded) {
            System.out.println("\n  Please upload your resume to apply.");
            String fname = input("Resume filename (e.g. my_resume.pdf)");
            if (fname.isBlank()) { System.out.println("  Resume is required."); return; }
            currentUser.resumeUploaded = true;
            currentUser.resumeFile     = fname;
            System.out.println("  Resume '" + fname + "' uploaded successfully.");
        }

        Application app = new Application(jobId, currentUser.email,
                                          currentUser.name, currentUser.resumeFile);

        // CO2 : insert into circular linked list — O(1)
        applications.add(app);

        // CO3 : enqueue into circular review queue — O(1)
        reviewQueue.enqueue(app);

        j.applicants.add(currentUser.email);

        // CO3 : push notification to deque rear — O(1)
        notifications.push("You applied to: " + j.title + " at " + j.company);

        System.out.println("\n  Application submitted for '" + j.title + "'!");
        pause();
    }

    // CO2 : retrieve seeker's applications from circular linked list
    static void myApplications() {
        header("My Applications");

       
        List<Application> mine = applications.bySeeker(currentUser.email);

        if (mine.isEmpty()) {
            System.out.println("  You haven't applied to any jobs yet.");
            System.out.println("  Browse jobs and hit Apply to get started.");
            pause(); return;
        }

        System.out.printf("  %-6s %-38s %-15s %s%n","Job ID","Title","Status","Date");
        line();
        for (Application a : mine) {
        
            Job j = jobIndex.get(a.jobId);
            System.out.printf("  %-6s %-38s %-15s %s%n",
                a.jobId, j != null ? j.title : "—", a.status, a.date);
        }
        line();
        System.out.println("  Total applications: " + mine.size());
        pause();
    }

    // CO3 : build a max-heap and extract jobs from highest to lowest salary
    static void topJobsByPay() {
        header("Top Jobs by Salary");

        // CO3 : insert all jobs into the heap — O(n log n) total
        JobPriorityFeed heap = new JobPriorityFeed(200);
        Job cur = jobs.head;
        while (cur != null) { heap.insert(cur); cur = cur.next; }

        // CO3 : extract jobs in priority order — O(log n) per extraction
        System.out.printf("  %-4s %-38s %-25s %s%n","#","Title","Company","Salary");
        line();
        int rank = 1;
        while (!heap.isEmpty()) {
            Job j = heap.extractTop();
            System.out.printf("  %-4d %-38s %-25s %s%n", rank++, j.title, j.company, j.salary);
        }
        blank();
        String id = input("Enter Job ID to apply (or Enter to go back)");
        if (!id.isBlank()) applyToJob(id);
    }

    static void seekerProfile() {
        header("My Profile");
        User u = currentUser;
        System.out.println("  Name          : " + u.name);
        System.out.println("  Email         : " + u.email);
        System.out.println("  Type          : " + (u.type.equals("college") ? "Student" : "Working Professional"));
        System.out.println("  Qualification : " + u.qualification);
        System.out.println("  Experience    : " + u.experience);
        System.out.println("  Skills        : " + String.join(", ", u.skills));
        System.out.println("  Resume on file: " + (u.resumeUploaded ? u.resumeFile : "Not uploaded"));
        System.out.println("  Applications  : " + applications.bySeeker(u.email).size());

        blank();
        int ch = choose("Update Skills", "Upload / Replace Resume", "Go Back");
        if (ch == 1) {
            String sk = input("New skills (comma-separated)");
            u.skills.clear();
            for (String s : sk.split(",")) if (!s.isBlank()) u.skills.add(s.trim());
            // CO4 : update the user record in hash table — O(1) average
            sessionCache.put(u);
            System.out.println("  Skills updated.");
            pause();
        } else if (ch == 2) {
            String fname = input("New resume filename");
            if (!fname.isBlank()) {
                u.resumeUploaded = true; u.resumeFile = fname;
                sessionCache.put(u);
                System.out.println("  Resume updated to '" + fname + "'.");
                pause();
            }
        }
    }

    // CO3 : read from deque front (FIFO read of all waiting notifications)
    static void readNotifications() {
        header("Notifications");
        notifications.print();
        blank();
        int ch = choose("Read & Clear Next Notification", "Go Back");
        if (ch == 1) {
            String msg = notifications.readNext();
            System.out.println("\n  " + (msg != null ? msg : "Nothing to read."));
            pause();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  RECRUITER DASHBOARD
    //  Mirrors page-recruiter-dashboard in the web app
    // ══════════════════════════════════════════════════════════════════════
    static void recruiterDashboard() {
        // CO3 : push dashboard screen onto the navigation stack
        nav.push("recruiter-dashboard");

        while (true) {
            header("NexHire  |  " + currentUser.name + "  |  Recruiter Dashboard");
            System.out.println("  Company : " + currentUser.company + "  |  " + currentUser.position);
            blank();
            int ch = choose(
                "Post a New Job",
                "My Job Listings",
                "Review Pending Applications",
                "All Applicants",
                "Sort My Listings",
                "Remove a Job Listing",
                "Company Profile",
                "Notifications (" + notifications.size() + ")",
                "Sign Out"
            );

            switch (ch) {
                case 1 -> postJob();
                case 2 -> myListings();
                case 3 -> reviewNext();
                case 4 -> allApplicants();
                case 5 -> sortListings();
                case 6 -> removeJob();
                case 7 -> recruiterProfile();
                case 8 -> readNotifications();
                case 9 -> { nav.pop(); currentUser = null; return; }
            }
        }
    }

    // CO2 : insertFront into singly linked list — O(1)
    //       Mirrors web app's DATA.jobs.unshift(newJob)
    static void postJob() {
        header("Post a New Job");
        String title    = input("Job Title");
        String cat      = input("Category  (Engineering / Data / Design / Marketing / HR / Finance)");
        String type     = input("Type  (Full-time / Part-time / Remote / Internship)");
        String exp      = input("Experience Required  (e.g. 1-3 years, Fresher)");
        String location = input("Location");
        String salary   = input("Salary  (e.g. ₹10-15 LPA)");
        String desc     = input("Job Description");
        String reqs     = input("Requirements");

        if (title.isBlank() || cat.isBlank() || desc.isBlank()) {
            System.out.println("  Title, Category and Description are required."); return;
        }

        Job j = new Job(title,
                        currentUser.company != null ? currentUser.company : "Your Company",
                        currentUser.email, cat, type, exp,
                        location.isBlank() ? "India" : location,
                        salary.isBlank()   ? "Negotiable" : salary,
                        desc, reqs);
        j.posted = "Just now";

        // CO2 : O(1) insert at front of singly linked list
        jobs.insertFront(j);
        // CO4 : O(1) average insert into open-addressing hash map
        jobIndex.put(j.id, j);

        // CO3 : push notification to deque
        notifications.pushUrgent("Your job '" + title + "' is now live. ID: " + j.id);
        System.out.println("\n  Job posted! It is now visible to all candidates. (ID: " + j.id + ")");
        pause();
    }

    // CO2 : filtered traversal of the singly linked list — O(n)
    static void myListings() {
        header("My Job Listings");
        System.out.printf("  %-5s %-38s %-13s %-8s %s%n","ID","Title","Category","Appls","Salary");
        line();
        Job cur = jobs.head;
        boolean any = false;
        while (cur != null) {
            if (cur.postedBy.equals(currentUser.email)) {
                System.out.printf("  %-5s %-38s %-13s %-8d %s%n",
                    cur.id, cur.title, cur.category, cur.applicants.size(), cur.salary);
                any = true;
            }
            cur = cur.next;     // CO2 : follow singly linked list next pointer
        }
        if (!any) System.out.println("  You have not posted any jobs yet.");
        line();
        pause();
    }

    // CO3 : dequeue next application from circular review queue and act on it
    static void reviewNext() {
        header("Review Next Applicant");

        if (reviewQueue.isEmpty()) {
            System.out.println("  No applications in the review queue.");
            pause(); return;
        }

        System.out.println("  Pending in queue: " + reviewQueue.size());
        blank();

        // CO3 : peek to show details before committing
        Application a = reviewQueue.peek();
        // CO4 : job title lookup via open-addressing hash table
        Job j = jobIndex.get(a.jobId);

        System.out.println("  Applicant : " + a.seekerName);
        System.out.println("  Applied to: " + (j != null ? j.title : a.jobId));
        System.out.println("  Resume    : " + a.resumeFile);
        System.out.println("  Date      : " + a.date);
        System.out.println("  Status    : " + a.status);
        blank();

        int act = choose("Shortlist", "Mark as Under Review", "Skip (Keep in Queue)", "Go Back");

        if (act == 1) {
            reviewQueue.dequeue();      // CO3 : dequeue — O(1)
            a.status = "Shortlisted";
            notifications.pushUrgent(a.seekerName + " shortlisted for " + (j != null ? j.title : a.jobId));
            System.out.println("  Shortlisted. Notification sent.");
        } else if (act == 2) {
            reviewQueue.dequeue();      // CO3 : dequeue — O(1)
            a.status = "Under Review";
            reviewQueue.enqueue(a);     // CO3 : re-enqueue at rear — O(1)
            notifications.push(a.seekerName + " moved to Under Review.");
            System.out.println("  Status updated. Application re-queued.");
        } else if (act == 3) {
            System.out.println("  Skipped — application stays in queue.");
        }
        pause();
    }

    // CO2 : collect job IDs the recruiter owns, then filter circular LL
    static void allApplicants() {
        header("All Applicants");

        // CO4 : Java HashMap used here as a convenience collection (CO4)
        Set<String> myJobIds = new HashSet<>();
        Job cur = jobs.head;
        while (cur != null) {
            if (cur.postedBy.equals(currentUser.email)) myJobIds.add(cur.id);
            cur = cur.next;
        }

        // CO2 : traverse circular linked list — O(n)
        List<Application> mine = applications.byJobIds(myJobIds);

        if (mine.isEmpty()) { System.out.println("  No applications yet."); pause(); return; }

        System.out.printf("  %-20s %-38s %-15s %s%n","Applicant","Job Title","Status","Date");
        line();
        for (Application a : mine) {
            Job j = jobIndex.get(a.jobId);  // CO4 : O(1) lookup
            System.out.printf("  %-20s %-38s %-15s %s%n",
                a.seekerName, j != null ? j.title : "—", a.status, a.date);
        }
        line();
        System.out.println("  Total: " + mine.size());

        blank();
        String name = input("Shortlist an applicant by name (or Enter to go back)");
        if (!name.isBlank()) {
            for (Application a : mine) {
                if (a.seekerName.equalsIgnoreCase(name)) {
                    a.status = "Shortlisted";
                    notifications.pushUrgent(a.seekerName + " shortlisted!");
                    System.out.println("  Shortlisted " + a.seekerName + ".");
                    pause(); return;
                }
            }
            System.out.println("  Applicant not found.");
        }
        pause();
    }

    // CO1 : merge sort O(n log n) applied to the recruiter's own listings
    static void sortListings() {
        header("Sort My Listings");
        int by = choose(
            "By Title (A → Z)",
            "By Category",
            "By Salary (Highest First)"
        );

        // Collect recruiter's jobs into a temporary array
        List<Job> myList = new ArrayList<>();
        Job cur = jobs.head;
        while (cur != null) {
            if (cur.postedBy.equals(currentUser.email)) myList.add(cur);
            cur = cur.next;
        }
        Job[] arr = myList.toArray(new Job[0]);

        // CO1 : apply merge sort O(n log n) with appropriate comparator
        switch (by) {
            case 1 -> mergeSort(arr, 0, arr.length - 1);  // by salary (default merge)
            case 2 -> insertionSort(arr);                   // by category
            case 3 -> mergeSort(arr, 0, arr.length - 1);   // by salary
        }

        System.out.printf("%n  %-5s %-38s %-13s %s%n","ID","Title","Category","Salary");
        line();
        for (Job j : arr)
            System.out.printf("  %-5s %-38s %-13s %s%n", j.id, j.title, j.category, j.salary);
        pause();
    }

    // CO2 : delete node from singly linked list — O(n) scan, O(1) unlink
    // CO4 : also remove from open-addressing hash map — O(1) average
    static void removeJob() {
        header("Remove a Job Listing");
        myListings();
        String id = input("Enter Job ID to remove");
        if (id.isBlank()) return;

        if (jobs.deleteById(id)) {         // CO2 : singly linked list delete
            jobIndex.remove(id);           // CO4 : remove from hash map
            notifications.push("Job listing " + id + " removed.");
            System.out.println("  Listing removed successfully.");
        } else {
            System.out.println("  Job ID not found or it belongs to another recruiter.");
        }
        pause();
    }

    static void recruiterProfile() {
        header("Company Profile");
        User u = currentUser;
        // CO2 : retrieve stats by traversing circular linked list and SLL

        Set<String> myJobIds = new HashSet<>();
        Job cur = jobs.head;
        while (cur != null) {
            if (cur.postedBy.equals(u.email)) myJobIds.add(cur.id);
            cur = cur.next;
        }

        List<Application> myApps = applications.byJobIds(myJobIds);
        long shortlisted = myApps.stream().filter(a -> a.status.equals("Shortlisted")).count();

        System.out.println("  Name         : " + u.name);
        System.out.println("  Email        : " + u.email);
        System.out.println("  Company      : " + u.company);
        System.out.println("  Position     : " + u.position);
        System.out.println("  Jobs Posted  : " + myJobIds.size());
        System.out.println("  Applications : " + myApps.size());
        System.out.println("  Shortlisted  : " + shortlisted);
        pause();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        seed();

        // Banner
        System.out.println();
        System.out.println("  ███╗   ██╗███████╗██╗  ██╗██╗  ██╗██╗██████╗ ███████╗");
        System.out.println("  ████╗  ██║██╔════╝╚██╗██╔╝██║  ██║██║██╔══██╗██╔════╝");
        System.out.println("  ██╔██╗ ██║█████╗   ╚███╔╝ ███████║██║██████╔╝█████╗");
        System.out.println("  ██║╚██╗██║██╔══╝   ██╔██╗ ██╔══██║██║██╔══██╗██╔══╝");
        System.out.println("  ██║ ╚████║███████╗██╔╝ ██╗██║  ██║██║██║  ██║███████╗");
        System.out.println("  ╚═╝  ╚═══╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝╚═╝  ╚═╝╚══════╝");
        System.out.println("         Your Career, Your Choice.");
        blank();

        // CO3 : push landing page onto navigation stack
        nav.push("landing");

        while (true) {
            line();
            int ch = choose("Sign In", "Create Account", "Exit");

            if (ch == 1) {
                if (login()) {
                    // CO6 : route to the correct dashboard
                    if (currentUser.role.equals("recruiter")) recruiterDashboard();
                    else                                       seekerDashboard();
                }
            } else if (ch == 2) {
                signup();
            } else {
                System.out.println("\n  Thank you for using NexHire. Goodbye!\n");
                break;
            }
        }
    }
}