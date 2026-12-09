import java.util.ArrayList;

// a student and its schedule
// the schedule holds both enrolled and waiting applications and is kept sorted by day and start time
public class Student {

    final String id;
    final String name;
    final String surname;
    final String department;
    final int year;
    final int gpa; // gpa multiplied by 100

    // applications sorted by (day, start); sessions here never overlap
    final ArrayList<Application> schedule = new ArrayList<>();

    Student(String id, String name, String surname, String department, int year, int gpa) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.department = department;
        this.year = year;
        this.gpa = gpa;
    }

    // returns the number of sessions whose week time is less than or equal to the given one this is also the place where a session with that week time would be inserted.
    int countUpTo(int weekTime) { // basically a binary search
        int lo = 0;
        int hi = schedule.size();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2; // middle of lo and hi, written this way to prevent overflow
            if (schedule.get(mid).course.weekStart <= weekTime) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo; // we get the count
    }

    // returns the application of this student to the course or null if there is none
    Application findApplication(Course course) {
        int i = countUpTo(course.weekStart) - 1;
        if (i >= 0 && schedule.get(i).course == course) {
            return schedule.get(i);
        }
        return null;
    }

    // puts the application into the schedule keeping the order with using countUpTo
    void addToSchedule(Application app) {
        schedule.add(countUpTo(app.course.weekStart), app);
    }

    // takes the application out of the schedule
    void removeFromSchedule(Application app) {
        // 2 separate courses in a student's schedule cannot have the same start time so the one just before the insert point is the course we want to remove
        int i = countUpTo(app.course.weekStart) - 1;
        schedule.remove(i);
    }
}
