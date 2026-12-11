# FoodCare

A Java Swing donation tracker for an object-oriented programming course. No external libraries are required. Java 8+ is supported (a current JDK can compile it with `--release 8`).

## Open in Eclipse
1. Import this folder as an existing Eclipse project.
2. Run `src/Main.java` as a Java Application.
3. Start on the dashboard as Guest; use Donor Profile to enter a name and destination.

## Features
- Dashboard with separate food meal estimates, prepared milk liters, Ramadan boxes and food record totals.
- Add grain, fresh food, canned food, powdered milk and Ramadan meals.
- Donation Manager: literal text search, category filters, numeric sorting, edit, delete and storage advice.
- Donor Profile: edit the donor name and destination.
- Reports & Export: live text preview and UTF-8 report export.
- Save/load to `donations.txt` in the working directory. Baseline files remain compatible.
- Unsaved-change indicator, save-before-close prompt, and confirmation before replacing unsaved data on load.
- Validated loading preserves the current session when a file is damaged. Saves use a temporary file and replacement.

Ramadan is managed as one accumulated meal total, not a history of separate transactions. Editing or deleting its manager row affects the entire total. The chart counts food and milk records; Ramadan is an indicator of whether any meals are recorded.

## Educational calculation rules
Grain quantity x4 meals, fresh x3, canned x2, powdered milk kg x2 liters; five Ramadan meals per box. Food quantity units are unspecified in the original requirements and remain labelled as quantity units. These are demonstration estimates, not nutritional guidance.

## OOP design
See [docs/OOP.md](docs/OOP.md) for the class relationships, responsibilities and presentation notes.

## Build and test (PowerShell)
```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -encoding UTF-8 -d bin src/*.java tests/*.java
java '-Djava.awt.headless=true' -cp bin FoodCareTests
java -cp bin Main
```
The tests exercise CRUD, validation, dirty state, repository failures, search/filter/sort, reports and disk persistence. They need no JUnit dependency and create their persistence files in a temporary directory.

## Version history
`main` starts with the working baseline. The first upgrade is developed on `feature/donation-management`, preserving the initial version for comparison.
