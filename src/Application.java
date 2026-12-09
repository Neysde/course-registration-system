/**
 * one application of a student to a course
 * its score and time are never change even when it moves between lists
 */
public class Application {

    final Student student;
    final Course course;
    final int score;
    final long time; // order of creation, a smaller value means an earlier application
    boolean enrolled; // it is true if it is holding a seat, false if it is on the waiting list
    int heapIndex = -1; // position inside the heap that currently holds it so we can drop a student faster

    Application(Student student, Course course, long time) {
        this.student = student;
        this.course = course;
        this.time = time;
        int m = student.department.equals(course.department) ? 1 : 0; // whether it is applying a course from its department
        this.score = 325 * m + 125 * student.year + student.gpa; // priority score
    }

    // true if this application is stronger than the other one
    boolean strongerThan(Application other) {
        if (score != other.score) {
            return score > other.score;
        }
        return time < other.time; // same score so the earlier one wins
    }
}
