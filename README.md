# Timetable Management System (Java)

A console-based Java project that collects subject and faculty details for B.Tech CE and IT departments, then generates and displays a weekday timetable with theory periods, lab slots, and a lunch break.

## Features
- Collects subjects and faculty names for CE and IT.
- Records whether a subject has a lab and the requested weekly lab frequency.
- Generates a Monday-to-Friday timetable.
- Includes a fixed lunch break and a dedicated lab period.
- Assigns available classroom labels to theory periods.
- Displays the generated timetable in a formatted console layout.

## Tech Stack
- Java
- Java Collections Framework (List, Map, Set)
- Console input with Scanner

## Requirements
- JDK 8 or later
- Terminal / command prompt

## Run locally
From the repository root:

```bash
javac TimetableSystem.java
java TimetableSystem
```

Follow the prompts to enter the CE and IT subjects, lab requirements, weekly lab frequency, and faculty names.

## Project structure
```text
Java-Project/
├── README.md
└── TimetableSystem.java
```

## Current limitations
This is an educational timetable generator, not a production scheduling solver. The current implementation uses shuffled subject lists and random lab-room assignment. It does not yet guarantee all real-world constraints such as faculty availability, room capacity, duplicate faculty assignments across departments, or globally optimal scheduling. Review and test generated schedules before using them operationally.

## Future improvements
- Add input validation for subject counts and lab frequencies.
- Prevent lab-room conflicts between departments in the same time slot.
- Reuse classrooms across different time slots while preventing same-slot collisions.
- Add faculty availability and workload constraints.
- Add automated tests for scheduling rules.
- Add CSV or PDF export.

## Author
Created as a Java learning project.