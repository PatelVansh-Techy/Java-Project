import java.util.*;

/**
 * Console-based weekly timetable generator for B.Tech CE and IT.
 * Classroom allocation is unique across departments within a time slot.
 * Lab rooms are unique across departments on the same day.
 */
public class TimetableSystem {
    private static final String[] DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    };
    private static final String[] TIME_SLOTS = {
        "09:00 - 09:50", "10:00 - 10:50", "11:00 - 11:50",
        "12:00 - 12:50", "01:00 - 02:40", "02:50 - 03:40"
    };
    private static final int LUNCH_SLOT = 3;
    private static final int LAB_SLOT = 4;
    private static final int[] THEORY_SLOTS = {0, 1, 2, 5};
    private static final String[] CLASSROOMS = {
        "Room-101", "Room-102", "Room-103", "Room-104", "Room-105",
        "Room-106", "Room-107", "Room-108", "Room-109", "Room-110"
    };
    private static final String[] LAB_ROOMS = {
        "A1-312", "A2-201", "A2-202", "A1-208"
    };

    private static final class Subject {
        final String name;
        final String faculty;
        final int labSessions;

        Subject(String name, String faculty, int labSessions) {
            this.name = name;
            this.faculty = faculty;
            this.labSessions = labSessions;
        }

        boolean hasLab() {
            return labSessions > 0;
        }
    }

    private static final class Department {
        final String name;
        final List<Subject> subjects;

        Department(String name, List<Subject> subjects) {
            this.name = name;
            this.subjects = subjects;
        }

        List<Subject> theorySubjects() {
            // Every subject can have theory periods, whether or not it has a lab.
            return new ArrayList<>(subjects);
        }

        int totalLabSessions() {
            int total = 0;
            for (Subject subject : subjects) total += subject.labSessions;
            return total;
        }
    }

    private final Scanner scanner = new Scanner(System.in);
    private Department ce;
    private Department it;
    private final Map<String, String[][]> schedules = new LinkedHashMap<>();

    public static void main(String[] args) {
        TimetableSystem app = new TimetableSystem();
        app.run();
    }

    private void run() {
        System.out.println("\n=== WEEKLY TIMETABLE GENERATOR ===");
        ce = readDepartment("B.Tech CE");
        it = readDepartment("B.Tech IT");

        if (ce.totalLabSessions() > DAYS.length || it.totalLabSessions() > DAYS.length) {
            System.out.println("\nA department can have at most " + DAYS.length
                    + " lab sessions because only one lab slot is available per day.");
            return;
        }

        generateSchedule();
        displaySchedule();
        System.out.println("\nNote: Any faculty-conflict warning needs manual review.");
    }

    private Department readDepartment(String departmentName) {
        System.out.println("\n--- " + departmentName + " ---");
        int count = readInt("Number of subjects (1-20): ", 1, 20);
        List<Subject> subjects = new ArrayList<>();
        Set<String> names = new HashSet<>();

        for (int i = 0; i < count; i++) {
            System.out.println("\nSubject " + (i + 1));
            String name = readNonEmpty("Subject name: ");
            while (!names.add(name.toLowerCase(Locale.ROOT))) {
                System.out.println("That subject is already entered in this department.");
                name = readNonEmpty("Enter a different subject name: ");
            }

            String answer = readYesNo("Does this subject have a lab? (yes/no): ");
            int labSessions = answer.equals("yes")
                    ? readInt("Lab sessions per week (1-5): ", 1, 5) : 0;
            String faculty = readNonEmpty("Faculty name: ");
            subjects.add(new Subject(name, faculty, labSessions));
        }
        return new Department(departmentName, subjects);
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Re-prompt with a clear message below.
            }
            System.out.println("Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private String readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
            if (value.equals("yes") || value.equals("no")) return value;
            System.out.println("Please enter yes or no.");
        }
    }

    private void generateSchedule() {
        schedules.put(ce.name, createEmptySchedule());
        schedules.put(it.name, createEmptySchedule());

        Map<String, Integer> theoryCursors = new HashMap<>();
        theoryCursors.put(ce.name, 0);
        theoryCursors.put(it.name, 0);

        List<Department> departments = Arrays.asList(ce, it);
        for (int day = 0; day < DAYS.length; day++) {
            Set<String> usedLabRooms = new HashSet<>();
            Set<String> labFaculty = new HashSet<>();

            for (Department department : departments) {
                String[][] schedule = schedules.get(department.name);
                schedule[day][LUNCH_SLOT] = "Lunch Break";
                Subject lab = labSubjectForDay(department, day);
                if (lab == null) {
                    schedule[day][LAB_SLOT] = "No lab scheduled";
                } else {
                    String room = firstAvailable(LAB_ROOMS, usedLabRooms);
                    if (room == null) {
                        schedule[day][LAB_SLOT] = "No lab room available";
                    } else if (!labFaculty.add(normalize(lab.faculty))) {
                        schedule[day][LAB_SLOT] = "Faculty conflict: " + lab.name
                                + " (" + lab.faculty + ")";
                    } else {
                        usedLabRooms.add(room);
                        schedule[day][LAB_SLOT] = lab.name + " | " + lab.faculty + " | " + room;
                    }
                }
            }

            for (int slot : THEORY_SLOTS) {
                Set<String> usedRooms = new HashSet<>();
                Set<String> usedFaculty = new HashSet<>();
                for (Department department : departments) {
                    List<Subject> candidates = department.theorySubjects();
                    int cursor = theoryCursors.get(department.name);
                    Subject selected = nextAvailableTheory(candidates, cursor, usedFaculty);
                    if (selected == null) {
                        schedules.get(department.name)[day][slot] = "Faculty conflict - review";
                        continue;
                    }
                    int selectedIndex = candidates.indexOf(selected);
                    theoryCursors.put(department.name, (selectedIndex + 1) % candidates.size());
                    String room = firstAvailable(CLASSROOMS, usedRooms);
                    if (room == null) {
                        schedules.get(department.name)[day][slot] = "No classroom available";
                    } else {
                        usedRooms.add(room);
                        usedFaculty.add(normalize(selected.faculty));
                        schedules.get(department.name)[day][slot] =
                                selected.name + " | " + selected.faculty + " | " + room;
                    }
                }
            }
        }
    }

    private String[][] createEmptySchedule() {
        String[][] schedule = new String[DAYS.length][TIME_SLOTS.length];
        for (String[] day : schedule) Arrays.fill(day, "Not assigned");
        return schedule;
    }

    private Subject nextAvailableTheory(List<Subject> candidates, int cursor,
                                        Set<String> usedFaculty) {
        for (int offset = 0; offset < candidates.size(); offset++) {
            Subject candidate = candidates.get((cursor + offset) % candidates.size());
            if (!usedFaculty.contains(normalize(candidate.faculty))) return candidate;
        }
        return null;
    }

    private Subject labSubjectForDay(Department department, int day) {
        int total = department.totalLabSessions();
        if (total == 0) return null;

        // Spread the requested lab sessions across the available weekdays.
        int sessionIndex = -1;
        for (int i = 0; i < total; i++) {
            int scheduledDay = (int) Math.floor((i + 0.5) * DAYS.length / total);
            if (scheduledDay == day) {
                sessionIndex = i;
                break;
            }
        }
        if (sessionIndex < 0) return null;

        int running = 0;
        for (Subject subject : department.subjects) {
            running += subject.labSessions;
            if (sessionIndex < running) return subject;
        }
        return null;
    }

    private String firstAvailable(String[] rooms, Set<String> used) {
        for (String room : rooms) if (!used.contains(room)) return room;
        return null;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private void displaySchedule() {
        System.out.println("\n================ WEEKLY TIMETABLE ================");
        for (int day = 0; day < DAYS.length; day++) {
            System.out.println("\n" + DAYS[day]);
            System.out.printf("%-19s | %-48s | %-48s%n",
                    "Time", ce.name, it.name);
            System.out.println(repeat("-", 122));
            for (int slot = 0; slot < TIME_SLOTS.length; slot++) {
                String time = TIME_SLOTS[slot];
                if (slot == LUNCH_SLOT) time += " (Lunch)";
                if (slot == LAB_SLOT) time += " (Lab)";
                System.out.printf("%-19s | %-48s | %-48s%n",
                        time,
                        schedules.get(ce.name)[day][slot],
                        schedules.get(it.name)[day][slot]);
            }
        }
    }

    private String repeat(String value, int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) result.append(value);
        return result.toString();
    }
}
