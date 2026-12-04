/**
 * one application of a student to a course.
 * its score and time are set once and never change, even when it moves between lists.
 */
public class Application {

    final Student student;
    final Course course;
    final int score;
    final long time; // order of creation, a smaller value means an earlier application
    boolean enrolled; // true if it holds a seat, false if it is on the waiting list
    int heapIndex = -1; // position inside the heap that currently holds it

    Application(Student student, Course course, long time) {
        this.student = student;
        this.course = course;
        this.time = time;
        // score = 325 * m + 125 * y + g
        int m = student.department.equals(course.department) ? 1 : 0;
        this.score = 325 * m + 125 * student.year + student.gpa;
    }

    /** true if this application is stronger than the other one */
    boolean strongerThan(Application other) {
        if (score != other.score) {
            return score > other.score;
        }
        return time < other.time; // same score, the earlier one wins
    }
}
