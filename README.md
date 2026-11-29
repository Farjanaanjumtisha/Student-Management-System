# Student Management System

**Course:** CSE Object-Oriented Programming (OOP) Laboratory  
**Technology Stack:** Java (JDK 25 / Java 17+ compatible), Java Swing, Pure Java Persistent CSV Storage  
**Editor:** Visual Studio Code (VS Code)

---

## 1. Project Introduction

The **Student Management System** is a complete Java Swing desktop application built for an Object-Oriented Programming laboratory course. It provides separate role-based interfaces for **Administrators** and **Students**, enabling full management of student records, academic course marks, automatic letter-grade & GPA calculation, and persistent data storage across application restarts.

---

## 2. Core Objectives

1. **Student Record Management (CRUD & Search):** Register, view, update, search, filter, and safely delete student records with unique Student ID enforcement.
2. **Academic Result & Grade Management:** Record course marks, prevent results for nonexistent students, update marks, compute letter grades and grade points centrally, and calculate cumulative GPA.
3. **Role-Based Access Control:** Separate Administrator Console and read-only Student Portal that protects private student contact details in the shared directory.
4. **Practical OOP Demonstration:** Implement Encapsulation, Inheritance, Polymorphism, and Abstraction cleanly in working Java code.

---

## 3. Application Features

### Module A — Administrator Console
- **Live Dashboard:** Real-time KPI cards (Total Students with UG/PG breakdown, Total Results, Average Marks, Active Departments), Quick Actions, and Recently Registered Students table.
- **Manage Students:** Register new Undergraduate or Postgraduate students, filter by Department / Semester / Program Type, search in real time, view full academic profiles, edit existing records, and delete records safely (with confirmation and isolated cascade cleanup of only that student's results).
- **Manage Results:** Add course marks for registered students, preview letter grades live as marks are typed, search results by Student ID with computed GPA summary, update marks with automatic grade recalculation, and delete results.
- **Search Students:** Dedicated search screen by Student ID, Full Name, or Department with clear empty-match feedback.

### Module B — Student Portal
- **Profile & Academic Details:** Read-only view of personal details (`Student ID`, `Full Name`, `Email`, `Phone`) and polymorphic academic details (`Program Type`, `Department`, `Semester`, `Major Track` / `Research Area`, `Cumulative GPA`).
- **My Results & GPA:** Course-wise examination results table with semester filter, letter grades, grade points, average marks, and cumulative GPA.
- **Permitted Student Directory:** Allows searching students by ID or Name while **protecting private information** (emails and phone numbers of other students are hidden, and all admin controls are excluded).

---

## 4. Demonstration Grading Scale

All grading rules are centralized in `com.studentmanagement.service.GradeCalculator` so a university's official grading policy can replace this demonstration scale in one place:

| Marks Range | Letter Grade | Grade Point |
| :--- | :---: | :---: |
| 80 – 100 | A+ | 4.00 |
| 75 – 79 | A | 3.75 |
| 70 – 74 | A- | 3.50 |
| 65 – 69 | B+ | 3.25 |
| 60 – 64 | B | 3.00 |
| 55 – 59 | B- | 2.75 |
| 50 – 54 | C+ | 2.50 |
| 45 – 49 | C | 2.25 |
| 40 – 44 | D | 2.00 |
| 0 – 39 | F | 0.00 |

---

## 5. Project Architecture

```text
StudentManagementSystem/
├── .gitignore
├── README.md
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── database/
│   ├── .gitkeep
│   ├── students.csv          (created automatically on first run)
│   ├── results.csv           (created automatically on first run)
│   └── users.csv             (created automatically on first run)
└── src/
    ├── main/java/com/studentmanagement/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── Student.java
    │   │   ├── UndergraduateStudent.java
    │   │   ├── PostgraduateStudent.java
    │   │   ├── Result.java
    │   │   └── UserAccount.java
    │   ├── database/
    │   │   ├── DatabaseException.java
    │   │   ├── DatabaseManager.java
    │   │   └── DatabaseInitializer.java
    │   ├── service/
    │   │   ├── StudentOperations.java
    │   │   ├── ResultOperations.java
    │   │   ├── StudentService.java
    │   │   ├── ResultService.java
    │   │   ├── GradeCalculator.java
    │   │   └── AuthService.java
    │   ├── ui/
    │   │   ├── LoginFrame.java
    │   │   ├── AdminDashboard.java
    │   │   ├── StudentDashboard.java
    │   │   ├── panels/
    │   │   │   ├── DashboardPanel.java
    │   │   │   ├── StudentPanel.java
    │   │   │   ├── ResultPanel.java
    │   │   │   ├── SearchPanel.java
    │   │   │   ├── ProfilePanel.java
    │   │   │   └── StudentResultsPanel.java
    │   │   └── dialogs/
    │   │       ├── AddStudentDialog.java
    │   │       ├── EditStudentDialog.java
    │   │       ├── StudentDetailsDialog.java
    │   │       ├── AddResultDialog.java
    │   │       └── EditResultDialog.java
    │   └── util/
    │       ├── UIHelper.java
    │       └── ValidationUtil.java
    └── test/java/com/studentmanagement/
        └── StudentManagementTest.java
```

---

## 6. Object-Oriented Programming (OOP) Implementation & Viva Guide

### 1. Encapsulation
- **Where:** `Student`, `UndergraduateStudent`, `PostgraduateStudent`, `Result`, `UserAccount`
- **How:** Every attribute (`studentId`, `fullName`, `email`, `phone`, `department`, `semester`, `marks`, `grade`, etc.) is declared `private`. External classes must go through constructors, getters, and validated setters (`setEmail`, `setSemester`, `setMarks`, etc.), which reject invalid values with clear `IllegalArgumentException` messages.

### 2. Inheritance
- **Where:** `UndergraduateStudent extends Student` and `PostgraduateStudent extends Student`
- **How:** Common attributes (`studentId`, `fullName`, `email`, `phone`, `department`, `semester`) and shared validation logic live once in `Student`. Both subclasses inherit them using `extends` and initialize the parent constructor via `super(...)`, adding only their specific fields (`majorTrack` vs. `researchTopic`).

### 3. Polymorphism
- **Where:** Overridden methods `getStudentType()`, `getAcademicDetails()`, `getProgramDetail()`, and `displayStudentInformation()` in `UndergraduateStudent` and `PostgraduateStudent`.
- **How:** Services, tables, `ProfilePanel`, and `StudentDetailsDialog` work with parent-class `Student` references (`Student s`). At runtime, Java dispatches `s.getStudentType()`, `s.getAcademicDetails()`, and `s.displayStudentInformation()` to the actual subclass implementation (`Undergraduate` vs. `Postgraduate`).

### 4. Abstraction
- **Where:**
  - Abstract class `Student` (`public abstract class Student` with abstract methods `getStudentType()`, `getAcademicDetails()`, `getProgramDetail()`, `setProgramDetail()`).
  - Interfaces `StudentOperations` (implemented by `StudentService`) and `ResultOperations` (implemented by `ResultService`).
- **How:** The UI and tests program against clean operation contracts without needing to know how records are stored or validated internally.

### Common Viva Questions & Quick Answers
- **Q: Why is `Student` an abstract class instead of a regular class?**  
  *A:* Every student in the system is either an `UndergraduateStudent` or a `PostgraduateStudent`. Making `Student` abstract prevents instantiating an incomplete generic student and forces every subclass to implement `getStudentType()` and `getAcademicDetails()`.
- **Q: How is `super()` used in your project?**  
  *A:* Both `UndergraduateStudent` and `PostgraduateStudent` call `super(studentId, fullName, email, phone, department, semester)` in their constructors to reuse the parent `Student` initialization and validation logic.
- **Q: How does your project prevent data loss or inconsistent results?**  
  *A:* `DatabaseManager` enforces unique Student IDs, rejects results for nonexistent Student IDs, writes data atomically via `.tmp` file replacement into `database/*.csv`, and when a student is deleted, removes only that student's results without affecting other students.
- **Q: Where are grading rules stored?**  
  *A:* All grading thresholds and grade points are centralized in `GradeCalculator.evaluate(double marks)`.

---

## 7. Demo Login Credentials

When the application runs for the first time with an empty `database/` folder, `DatabaseInitializer` seeds an administrator account and sample student records:

- **Administrator:** Username `admin` | Password `admin123`
- **Sample Student:** Username `CSE-2023-001` | Password `student123`
- *(Any newly registered student automatically gets a student login with Username = their Student ID and Password = `student123`.)*

---

## 8. How to Run in VS Code

1. Open the project folder (`StudentManagementSystem`) in **Visual Studio Code**.
2. Install the **Extension Pack for Java** (if not already installed).
3. Open `src/main/java/com/studentmanagement/Main.java` and click **Run**, or open **Run and Debug (`Ctrl+Shift+D`)** and select **Run Student Management System**.

### Run from Terminal (PowerShell)

```powershell
# Compile main & test sources
New-Item -ItemType Directory -Force -Path bin | Out-Null
$sources = (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d bin $sources

# Run the Desktop Application
java -cp bin com.studentmanagement.Main

# Run the Automated Verification Suite
java -cp bin com.studentmanagement.StudentManagementTest
```

---

## 9. Testing Information

Automated verification is located in `src/test/java/com/studentmanagement/StudentManagementTest.java` and checks:
- Polymorphism & Inheritance (`UndergraduateStudent` / `PostgraduateStudent` via `Student` reference)
- Encapsulation validation guards (`ValidationUtil` and model setters)
- Centralized `GradeCalculator` boundary values and invalid-marks rejection
- Student CRUD, duplicate Student ID rejection, search & filtering
- Result CRUD, nonexistent student rejection, automatic grade & GPA calculation
- Data persistence across simulated application restarts
- Safe cascade deletion (unrelated records untouched)
- Admin & Student authentication
- Swing UI frame & modal dialog construction smoke tests
