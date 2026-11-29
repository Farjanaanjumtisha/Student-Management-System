package com.studentmanagement.model;

/**
 * Represents a Bachelor's (undergraduate) student.
 *
 * OOP Concepts demonstrated here:
 *   Inheritance  - uses "extends Student" and calls super(...) constructor.
 *   Polymorphism - overrides getStudentType() and getAcademicDetails()
 *                  so the same method gives different output for each student type.
 */
public class UndergraduateStudent extends Student {

    private String majorTrack; // e.g. "Software Engineering", "AI"

    public UndergraduateStudent(String studentId, String fullName, String email,
                                String phone, String department, int semester,
                                String majorTrack) {
        super(studentId, fullName, email, phone, department, semester); // parent constructor
        this.majorTrack = (majorTrack == null || majorTrack.isBlank()) ? "General" : majorTrack;
    }

    // ── Polymorphism: different answers for different student types ────────────
    @Override
    public String getStudentType() {
        return "Undergraduate";
    }

    @Override
    public String getAcademicDetails() {
        return "BSc Program  |  Major: " + majorTrack + "  |  Semester " + getSemester() + " of 8";
    }

    @Override
    public String getProgramDetail()          { return majorTrack; }

    @Override
    public void   setProgramDetail(String v)  { this.majorTrack = v; }
}
