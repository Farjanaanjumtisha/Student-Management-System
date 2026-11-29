package com.studentmanagement.model;

/**
 * Represents a Master's (postgraduate) student.
 *
 * OOP Concepts demonstrated here:
 *   Inheritance  - uses "extends Student" and calls super(...) constructor.
 *   Polymorphism - overrides getStudentType() and getAcademicDetails().
 */
public class PostgraduateStudent extends Student {

    private String researchTopic; // e.g. "Machine Learning", "Federated Systems"

    public PostgraduateStudent(String studentId, String fullName, String email,
                               String phone, String department, int semester,
                               String researchTopic) {
        super(studentId, fullName, email, phone, department, semester); // parent constructor
        this.researchTopic = (researchTopic == null || researchTopic.isBlank()) ? "Thesis Track" : researchTopic;
    }

    // ── Polymorphism: different answers for different student types ────────────
    @Override
    public String getStudentType() {
        return "Postgraduate";
    }

    @Override
    public String getAcademicDetails() {
        return "MSc Program  |  Research: " + researchTopic + "  |  Semester " + getSemester();
    }

    @Override
    public String getProgramDetail()          { return researchTopic; }

    @Override
    public void   setProgramDetail(String v)  { this.researchTopic = v; }
}
