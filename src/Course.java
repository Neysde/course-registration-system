/**
 * a course which has one session each week, its students and its waiting list.
 */
public class Course {

    // day names in order, their index will be used for sorting
    static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    final String code;
    final String department; // department code of the lecture (like CMPE)
    final int capacity; // course capacity
    final int minGpa; // multiplied by 100 like the student gpa
    final String day;
    final String startText; // course start time and end time texts written in input kept for printing
    final String endText;
    final int start; // minutes from midnight (00:00) (midnight-start time)
    final int end; // (midnight-end time)
    final int weekStart; // course start time counted in minutes from monday 00:00. used to order a schedule (can do a single comparison, normally need to compare days first)
    final String building;
    int buildingNode = -1; // node id of the building in the campus map (phase 2 only)

    // weakest enrolled application stays on top so it can be replaced quickly
    final ApplicationHeap enrolled = new ApplicationHeap(false);
    // strongest waiting application stays on top so it can be promoted quickly
    final ApplicationHeap waiting = new ApplicationHeap(true);

    Course(String code, int capacity, int minGpa, String day, String startText, String endText, String building) {
        this.code = code;
        this.capacity = capacity;
        this.minGpa = minGpa;
        this.day = day;
        this.startText = startText;
        this.endText = endText;
        this.start = parseTime(startText);
        this.end = parseTime(endText);
        this.weekStart = dayIndex(day) * 24 * 60 + start;
        this.building = building;

        // the department is the part of the code before the first digit
        int i = 0;
        while (i < code.length() && !Character.isDigit(code.charAt(i))) {
            i++;
        }
        this.department = code.substring(0, i);
    }

    // turns "HH:MM" into minutes from midnight
    static int parseTime(String text) {
        int colon = text.indexOf(':');
        return Integer.parseInt(text.substring(0, colon)) * 60 + Integer.parseInt(text.substring(colon + 1)); // converts hour into minutes than adds remaining minutes
    }

    // returns 0 to 4 from Mon to Fri
    static int dayIndex(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equals(day)) {
                return i;
            }
        }
        return DAYS.length; // unknown day, put it after friday
    }
}
