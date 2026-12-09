import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * CMPE250 Project 2 - Course Registration System
 *
 * Starter code. Reading the input, splitting each line into words and writing the
 * output are already done for you. Your job is to fill in the TODO parts; you are
 * free to add any number of new classes and to change this file as you like.
 *
 * Usage:
 *   Phase 1: java -cp src Main 1 <input_file> <output_file>
 *   Phase 2: java -cp src Main 2 <graph_file> <input_file> <output_file>
 *
 * Reminder: java.util.ArrayList is the only class you may use from java.util.
 */
public class Main {

    // all students and courses, found by id or code
    static final HashTable<Student> students = new HashTable<>(600000); // we set our expectations as max student given in description
    static final HashTable<Course> courses = new HashTable<>(10000); // max courses given in description

    // students and courses in the order they were added (used by the reports)
    static final ArrayList<Student> studentList = new ArrayList<>();
    static final ArrayList<Course> courseList = new ArrayList<>();

    // students sorted by id for the StudentRegistration report, only the first sortedCount are valid
    static Student[] sortedStudents = new Student[0];
    static int sortedCount = 0;

    static CampusGraph graph; // null in phase 1
    static int currentPhase;
    static long applicationClock = 0; // grows with every new application to keep their order

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Usage: java Main 1 <input> <output>  |  java Main 2 <graph> <input> <output>");
            return;
        }

        int phase = Integer.parseInt(args[0]);
        currentPhase = phase;
        String inputFile;
        String outputFile;

        if (phase == 2) {
            String graphFile = args[1];
            inputFile = args[2];
            outputFile = args[3];
            readGraph(graphFile);
        } else {
            inputFile = args[1];
            outputFile = args[2];
        }

        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile));

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(" "); // splitting on one space does not use a regex, so it is faster than "\\s+"

            String result;
            switch (p[0]) {
                case "AddStudent":            // AddStudent <ID> <Name> <Surname> <Department> <Year> <GPA>
                    result = addStudent(p[1], p[2], p[3], p[4], p[5], p[6]);
                    break;
                case "AddCourse":             // AddCourse <Code> <Capacity> <MinGPA> <Day> <Start> <End> <Building>
                    result = addCourse(p[1], p[2], p[3], p[4], p[5], p[6], p[7]);
                    break;
                case "Apply":                 // Apply <StudentID> <CourseCode>
                    result = apply(p[1], p[2]);
                    break;
                case "Drop":                  // Drop <StudentID> <CourseCode>
                    result = drop(p[1], p[2]);
                    break;
                case "GetRegistrationStatus": // GetRegistrationStatus <StudentID> <CourseCode>
                    result = getRegistrationStatus(p[1], p[2]);
                    break;
                case "GetStudent":            // GetStudent <StudentID>
                    result = getStudent(p[1]);
                    break;
                case "GetCourse":             // GetCourse <CourseCode>
                    result = getCourse(p[1]);
                    break;
                case "CourseOccupancy":       // CourseOccupancy
                    result = courseOccupancy();
                    break;
                case "StudentRegistration":   // StudentRegistration
                    result = studentRegistration();
                    break;
                case "Route":                 // Route <NodeA> <NodeB>
                    result = route(phase, p[1], p[2]);
                    break;
                default:
                    result = "ERROR";
            }

            // A result may span several lines; separate them with '\n' inside the string.
            writer.write(result);
            writer.write('\n');
        }

        reader.close();
        writer.close();
    }

    // ------------------------------------------------------------------ Phase 2 input

    /** Reads the campus map. Every line of the file is "<NodeA> <NodeB> <Minutes>". */
    static void readGraph(String graphFile) throws IOException {
        graph = new CampusGraph();
        BufferedReader reader = new BufferedReader(new FileReader(graphFile));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(" "); // splitting on one space does not use a regex, so it is faster than "\\s+"
            String nodeA = p[0];
            String nodeB = p[1];
            int minutes = Integer.parseInt(p[2]);
            // TODO: store the path between nodeA and nodeB
            graph.addPath(nodeA, nodeB, minutes);
        }
        reader.close();
        graph.build(); // turn the collected paths into adjacency arrays
    }

    // ------------------------------------------------------------------ commands
    // Each method returns exactly the text that must be printed for the command
    // (see the description for the formats). All arguments are given as they appear
    // in the input; convert them (numbers, GPA, times) as you need.

    static String addStudent(String id, String name, String surname, String department, String year, String gpa) {
        // TODO
        if (students.contains(id)) {
            return "Student " + id + " already exists.";
        }
        Student s = new Student(id, name, surname, department, Integer.parseInt(year), parseHundredths(gpa));
        students.put(id, s); // add student to hashtable and list
        studentList.add(s);
        return "Student " + name + " " + surname + " (" + id + ") added.";
    }

    static String addCourse(String code, String capacity, String minGpa, String day, String start, String end,
                            String building) {
        // TODO
        if (courses.contains(code)) {
            return "Course " + code + " already exists.";
        }
        Course c = new Course(code, Integer.parseInt(capacity), parseHundredths(minGpa), day, start, end, building);
        if (graph != null) {
            c.buildingNode = graph.nodeId(building); // the building is only used in phase 2
        }
        courses.put(code, c); // add course hashtable and list
        courseList.add(c);
        return "Course " + code + " added.";
    }

    static String apply(String studentId, String courseCode) {
        // TODO
        Student s = students.get(studentId);
        Course c = courses.get(courseCode);
        if (s == null || c == null) {
            return "ERROR";
        }
        String rejected = studentId + " rejected from " + courseCode + ": "; // rejection string (we append the reason after it)

        // already applied
        if (s.findApplication(c) != null) {
            return rejected + "already applied.";
        }
        // gpa
        if (s.gpa < c.minGpa) {
            return rejected + "insufficient GPA.";
        }
        // find the courses right before and right after our c on the same day
        int pos = s.countUpTo(c.weekStart);
        Course prev = pos > 0 ? s.schedule.get(pos - 1).course : null; // course right before
        Course next = pos < s.schedule.size() ? s.schedule.get(pos).course : null; // course right after
        // whether the prev and next courses in the same day? (if they are not in the same day we do not have to worry about their time conflicts)
        if (prev != null && !prev.day.equals(c.day)) {
            prev = null;
        }
        if (next != null && !next.day.equals(c.day)) {
            next = null;
        }
        // time conflict, the session before is checked first
        if (prev != null && prev.end > c.start) {
            return rejected + "time conflict with " + prev.code + ".";
        }
        if (next != null && c.end > next.start) {
            return rejected + "time conflict with " + next.code + ".";
        }

        // walking time between the neighbour sessions for phase 2
        if (currentPhase == 2) {
            if (prev != null && walkingTime(prev, c) > c.start - prev.end) {
                return rejected + "cannot reach on time.";
            }
            if (next != null && walkingTime(c, next) > next.start - c.end) {
                return rejected + "cannot reach on time.";
            }
        }

        // student passed the checks it is eligible so create the application to the given course
        Application app = new Application(s, c, applicationClock++);
        s.addToSchedule(app);

        // if course is not full
        if (c.enrolled.size() < c.capacity) {
            enroll(app);
            return studentId + " enrolled in " + courseCode + ".";
        }
        // if course is full try to take the seat of the student with least score
        Application weakest = c.enrolled.peek();
        if (app.strongerThan(weakest)) {
            c.enrolled.remove(weakest);
            putOnWaitingList(weakest);
            enroll(app);
            return studentId + " enrolled in " + courseCode + ", " + weakest.student.id + " moved to waiting list.";
        }
        putOnWaitingList(app); // if student cannot take the seat put it into waiting list
        return studentId + " added to waiting list of " + courseCode + ".";
    }

    static String drop(String studentId, String courseCode) {
        // TODO
        Student s = students.get(studentId);
        Course c = courses.get(courseCode);
        if (s == null || c == null) {
            return "ERROR";
        }
        Application app = s.findApplication(c);
        if (app == null) {
            return studentId + " is not registered or waiting for " + courseCode + ".";
        }
        s.removeFromSchedule(app);
        if (!app.enrolled) { // if student is not in main list remove it from waiting list
            c.waiting.remove(app);
            return studentId + " removed from waiting list of " + courseCode + ".";
        }
        c.enrolled.remove(app);
        if (c.waiting.isEmpty()) { // we cannot put the strongest student in the waiting list to actual list since there is no student in waiting list
            return studentId + " dropped " + courseCode + ".";
        }
        // the strongest waiting student takes the free seat
        Application promoted = c.waiting.poll();
        enroll(promoted);
        return studentId + " dropped " + courseCode + ", " + promoted.student.id + " promoted from waiting list.";
    }

    static String getRegistrationStatus(String studentId, String courseCode) {
        // TODO
        Student s = students.get(studentId);
        Course c = courses.get(courseCode);
        // only a missing course is an error here. an unknown student simply prints has no application message
        if (c == null) {
            return "ERROR";
        }
        Application app = null;
        if (s != null) {
            app = s.findApplication(c); // find the application that student made
        }
        if (app == null) {
            return studentId + " has no application for " + courseCode + ".";
        }
        if (app.enrolled) {
            return studentId + " is enrolled in " + courseCode + ".";
        }
        return studentId + " is on the waiting list of " + courseCode + ".";
    }

    static String getStudent(String studentId) {
        // TODO
        Student s = students.get(studentId);
        if (s == null) {
            return "ERROR";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Schedule of ").append(s.id).append(" (").append(s.name).append(' ').append(s.surname).append("):"); // always printed part unless error
        if (s.schedule.isEmpty()) {
            return sb.append(" empty.").toString();
        }
        // the schedule is already kept in chronological order
        for (int i = 0; i < s.schedule.size(); i++) {
            Application app = s.schedule.get(i);
            Course c = app.course;
            sb.append("\n- ").append(c.code).append(" (").append(c.day).append(' ').append(c.startText).append('-')
                    .append(c.endText).append(", ").append(c.building).append("): ").append(statusText(app));
        }
        return sb.toString();
    }

    static String getCourse(String courseCode) {
        // TODO
        Course c = courses.get(courseCode);
        if (c == null) {
            return "ERROR";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Roster for ").append(c.code).append(" (").append(c.enrolled.size()).append('/').append(c.capacity).append("):\nEnrolled: "); // always printed part unless error
        appendRoster(sb, c.enrolled.sortedStrongestFirst()); // we sort the heap, write every enrolled student (with id and score) then append to the output.
        sb.append("\nWaiting: ");
        appendRoster(sb, c.waiting.sortedStrongestFirst()); // similar logic with enrolled heap
        return sb.toString();
    }

    static String courseOccupancy() {
        // TODO
        Course[] list = new Course[courseList.size()];
        for (int i = 0; i < list.length; i++) { // copy the entries of courseList to list
            list[i] = courseList.get(i);
        }
        // higher fill ratio first compared with cross multiplication
        MergeSort.sort(list, new Ordering<Course>() {
            @Override
            public boolean before(Course a, Course b) { // is a's ratio is bigger than b (if yes, a comes before b)
                long left = (long) a.enrolled.size() * b.capacity;
                long right = (long) b.enrolled.size() * a.capacity;
                if (left != right) {
                    return left > right;
                }
                return a.code.compareTo(b.code) < 0; // if ratios are equal ties are broken by course code in ascending order
            }
        });
        StringBuilder sb = new StringBuilder("Course occupancy:");
        for (Course c : list) { // append the output for each course from the sorted list
            sb.append("\n- ").append(c.code).append(": ").append(c.enrolled.size()).append('/').append(c.capacity)
                    .append(" (waiting: ").append(c.waiting.size()).append(')');
        }
        return sb.toString();
    }

    // list all students sorted by id in ascending order
    static String studentRegistration() {
        // TODO
        updateSortedStudents(); // sort the unsorted students first and update our sortedStudents array
        StringBuilder sb = new StringBuilder("Student registrations:");
        for (int i = 0; i < sortedCount; i++) { // get every student one by one check whether their schedule is empty, if empty put none, if not, iterate through its schedule and put its course and their status
            Student s = sortedStudents[i];
            sb.append("\n- ").append(s.id).append(": ");
            if (s.schedule.isEmpty()) {
                sb.append("none");
                continue;
            }
            for (int j = 0; j < s.schedule.size(); j++) {
                Application app = s.schedule.get(j);
                if (j > 0) {
                    sb.append(", ");
                }
                sb.append(app.course.code).append(" (").append(statusText(app)).append(')');
            }
        }
        return sb.toString();
    }

    // shortest walk from nodeA to nodeB
    static String route(int phase, String nodeA, String nodeB) {
        if (phase == 1) {
            return "ERROR";
        }
        // TODO
        int a = graph.nodeId(nodeA);
        int b = graph.nodeId(nodeB);
        int d = graph.distance(a, b);
        if (d == CampusGraph.INF) {
            return "Cannot reach " + nodeB + " from " + nodeA + ".";
        }
        return "Shortest walk from " + nodeA + " to " + nodeB + " is " + d + " minutes.";
    }

    // helper methods

    // turns a number with two decimals (like 3.20 to 320)
    static int parseHundredths(String text) {
        return Integer.parseInt(text.replace(".", ""));
    }

    // walking time between the buildings of two courses
    static int walkingTime(Course from, Course to) {
        if (from.building.equals(to.building)) {
            return 0;
        }
        return graph.distance(from.buildingNode, to.buildingNode);
    }

    // enrolls the student to that course
    static void enroll(Application app) {
        app.enrolled = true;
        app.course.enrolled.add(app);
    }

    // puts the student to waiting list of that course
    static void putOnWaitingList(Application app) {
        app.enrolled = false;
        app.course.waiting.add(app);
    }

    static String statusText(Application app) {
        return app.enrolled ? "ENROLLED" : "WAITING";
    }

    // writes "id (score), id (score), ..." or "none" for an empty list
    static void appendRoster(StringBuilder sb, Application[] apps) {
        if (apps.length == 0) {
            sb.append("none");
            return;
        }
        for (int i = 0; i < apps.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(apps[i].student.id).append(" (").append(apps[i].score).append(')');
        }
    }


    // keeps sortedStudents sorted by id.
    // only the students added since the last report are sorted, then merged with the old sorted part.
    static void updateSortedStudents() {
        int total = studentList.size();
        if (sortedCount == total) {
            return;
        }
        Ordering<Student> byId = new Ordering<Student>() {
            @Override
            public boolean before(Student a, Student b) { // our compare function for students
                return a.id.compareTo(b.id) < 0;
            }
        };
        int newCount = total - sortedCount;
        Student[] fresh = new Student[newCount]; // unsorted students
        for (int i = 0; i < newCount; i++) {
            fresh[i] = studentList.get(sortedCount + i);
        }
        MergeSort.sort(fresh, byId); // sort the unsorted students
        Student[] merged = new Student[total]; // the array we merge previously sorted array and newly sorted array
        MergeSort.merge(sortedStudents, 0, sortedCount, fresh, 0, newCount, merged, 0, byId); // merge the newly sorted ones with previously sorted array and put them into merged
        sortedStudents = merged;
        sortedCount = total;
    }
}
