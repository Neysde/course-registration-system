import java.util.ArrayList;

/**
 * a student and its active schedule.
 * the schedule holds both enrolled and waiting applications, kept sorted by day and start time.
 */
public class Student {

    final String id;
    final String name;
    final String surname;
    final String department;
    final int year;
    final int gpa; // gpa multiplied by 100, for example 3.50 is kept as 350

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

    /** returns the application of this student to the course, or null if there is none */
    Application findApplication(Course course) {
        for (int i = 0; i < schedule.size(); i++) {
            Application app = schedule.get(i);
            if (app.course == course) {
                return app;
            }
        }
        return null;
    }

    /**
     * returns the number of sessions whose week time is less than or equal to the given one.
     * this is also the place where a session with that week time would be inserted.
     */
    int countUpTo(int weekTime) {
        int lo = 0;
        int hi = schedule.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (schedule.get(mid).course.weekStart <= weekTime) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /** puts the application into the schedule keeping the order */
    void addToSchedule(Application app) {
        schedule.add(countUpTo(app.course.weekStart), app);
    }

    /** takes the application out of the schedule */
    void removeFromSchedule(Application app) {
        // sessions never share a start time, so the one just before the insert point is ours
        int i = countUpTo(app.course.weekStart) - 1;
        if (i < 0 || schedule.get(i) != app) {
            // should not happen, fall back to a plain search
            i = schedule.indexOf(app);
        }
        schedule.remove(i);
    }
}
