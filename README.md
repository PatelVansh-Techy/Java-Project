# Timetable Management System (Java)

A command-line timetable generator for two academic departments: **B.Tech CE** and **B.Tech IT**. It collects subject, faculty, and lab-frequency details, then builds a Monday-to-Friday timetable.

## Features

- Interactive input for both departments.
- Validates subject counts, non-empty names, yes/no answers, and lab frequency.
- Rejects duplicate subject names within a department.
- Generates four theory periods, one lunch break, and one lab period per weekday.
- Rotates theory subjects through the available periods.
- Reuses classrooms across different periods while preventing the same classroom from being assigned to both departments in one period.
- Spreads requested lab sessions across the five weekdays.
- Prevents the same lab room from being assigned to both departments on the same day.
- Flags a faculty double-booking instead of silently assigning that faculty to two departments in the same period.

## Tech stack

- Java (JDK 8+)
- Java Collections Framework
- Console input with `Scanner`

## Run locally

Open Terminal in the repository folder:

```bash
javac TimetableSystem.java
java TimetableSystem
```

Enter the subject details when prompted. Lab frequency must be between 1 and 5. Since the timetable has one lab period per weekday, each department can request at most five lab sessions per week.

## Project structure

```text
Java-Project/
├── README.md
└── TimetableSystem.java
```

## Scheduling rules and limitations

- The timetable is a learning-project scheduler, not a complete university timetabling solver.
- It does not model faculty availability outside the entered assignments, room capacity, student-group clashes, holidays, or preferred teaching times.
- When both departments need the same faculty in the same slot, the affected cell is marked for manual review. The program does not automatically reschedule that class to another period.
- Theory subjects rotate through the periods; this is not an optimization algorithm and does not guarantee an ideal weekly distribution.

Review the generated timetable before using it for real academic operations.

## Possible next improvements

- Add automated tests for scheduling constraints.
- Add faculty availability and workload management.
- Add automatic conflict resolution and rescheduling.
- Export timetables to CSV or PDF.
- Add a graphical user interface.

## Author

Created as a Java learning project.
