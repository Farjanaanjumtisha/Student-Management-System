# Student Management System

A java Swing desktop application built for the CSE Object-Oriented Programming Laboratory course 

---

## What This Project Does

This application lets a school administrator manage student records and academic results. Students can log in to view their own profile, results, and GPA.

**Admin can:**
- Add, edit, delete, and search students
- Add, edit, delete, and search academic results
- View the dashboard with live statistics

**Students can:**
- View their own profile
- View their own results and GPA
- Browse the student directory

---

## OOP Concepts Demonstrated

| Concept | Where You Can See It |
|---------|----------------------|
| **Encapsulation** | `Student.java` and `Result.java` — private fields with public getters/setters |
| **Inheritance** | `UndergraduateStudent` and `PostgraduateStudent` both extend `Student` using `super()` |
| **Polymorphism** | Both subclasses override `getStudentType()` and `getAcademicDetails()` differently |
| **Abstraction** | `Student` is an abstract class with two abstract methods that subclasses must implement |

---

## Project Structure (12 files)

```
src/main/java/com/studentmanagement/
│
├── Main.java                        ← Entry point, starts the app
│
├── model/
│   ├── Student.java                 ← Abstract base class (Encapsulation + Abstraction)
│   ├── UndergraduateStudent.java    ← Extends Student (Inheritance + Polymorphism)
│   ├── PostgraduateStudent.java     ← Extends Student (Inheritance + Polymorphism)
│   └── Result.java                 ← Holds one course result record
│
├── service/
│   ├── StudentService.java          ← All student business logic (add, edit, delete, search)
│   ├── ResultService.java           ← All result business logic
│   └── GradeCalculator.java        ← Converts marks → letter grade + grade point
│
├── database/
│   └── DataStore.java              ← Reads and writes data to plain text files
│
└── ui/
    ├── LoginFrame.java             ← Login window
    ├── AdminDashboard.java         ← Full admin interface (tabbed: Students, Results, Dashboard)
    └── StudentDashboard.java       ← Student view (tabbed: Profile, My Results, Directory)
```

---

## Data Storage

Data is saved in simple pipe-separated text files inside the `database/` folder.
No external database or library is needed — pure Java only.

| File | What It Stores |
|------|---------------|
| `database/students.txt` | Student records |
| `database/results.txt` | Academic result records |
| `database/users.txt` | Login credentials |

---

## Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Student | `CSE-2023-001` | `student123` |
| Student | `CSE-2023-002` | `student123` |
| Student | `CSE-2023-003` | `student123` |

> New students automatically get a login with their Student ID as username and `student123` as password.

---

## Grading Scale

| Marks | Grade | Grade Point |
|-------|-------|-------------|
| 80–100 | A+ | 4.00 |
| 75–79 | A | 3.75 |
| 70–74 | A- | 3.50 |
| 65–69 | B+ | 3.25 |
| 60–64 | B | 3.00 |
| 55–59 | B- | 2.75 |
| 50–54 | C+ | 2.50 |
| 45–49 | C | 2.25 |
| 40–44 | D | 2.00 |
| 0–39 | F | 0.00 |

> To change the grading scale, edit only `GradeCalculator.java`. Everything else updates automatically.

---

## How to Run

### Requirements
- Java JDK 11 or higher
- VS Code with Extension Pack for Java (optional but recommended)

### Compile

```powershell
cd "e:\Student mangment"
New-Item -ItemType Directory -Force -Path bin | Out-Null
Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName + '"' } | Out-File -FilePath sources.txt -Encoding ascii
.\compile.bat
```

Or simply open the project in VS Code and press **F5** to run.

### Run

```powershell
java -cp bin com.studentmanagement.Main
```

---

## Technologies Used

- **Language:** Java (JDK 11+)
- **GUI:** Java Swing
- **Storage:** Plain text files (no external database)
- **Editor:** Visual Studio Code
- **Version Control:** Git / GitHub

---

## Author

**Farjana Anjum Tisha**
CSE OOP Laboratory Project
