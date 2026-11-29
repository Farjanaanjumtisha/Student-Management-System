package com.studentmanagement.model;

/**
 * Abstract base class for every student in the system.
 *
 * OOP Concepts demonstrated here:
 *   Encapsulation - all fields are private; accessed only via getters/setters.
 *   Abstraction   - abstract methods force every subclass to supply their own answers.
 */
public abstract class Student {

    // ── Encapsulation: private fields ─────────────────────────────────────────
    private String studentId;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private int    semester;

    // Constructor used by all subclasses via super(...)
    public Student(String studentId, String fullName, String email,
                   String phone, String department, int semester) {
        this.studentId  = studentId;
        this.fullName   = fullName;
        this.email      = email;
        this.phone      = phone;
        this.department = department;
        this.semester   = semester;
    }

    // ── Abstraction: subclasses MUST implement these ───────────────────────────
    public abstract String getStudentType();     // "Undergraduate" or "Postgraduate"
    public abstract String getAcademicDetails(); // program description
    public abstract String getProgramDetail();   // major track or research topic
    public abstract void   setProgramDetail(String value);

    // ── Getters and Setters (Encapsulation) ───────────────────────────────────
    public String getStudentId()           { return studentId; }

    public String getFullName()            { return fullName; }
    public void   setFullName(String v)    { this.fullName = v; }

    public String getEmail()               { return email; }
    public void   setEmail(String v)       { this.email = v; }

    public String getPhone()               { return phone; }
    public void   setPhone(String v)       { this.phone = v; }

    public String getDepartment()          { return department; }
    public void   setDepartment(String v)  { this.department = v; }

    public int    getSemester()            { return semester; }
    public void   setSemester(int v)       { this.semester = v; }

    @Override
    public String toString() {
        return studentId + " - " + fullName;
    }
}
