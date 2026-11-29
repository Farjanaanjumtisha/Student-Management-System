package com.studentmanagement.model;

// Undergraduate student (Inheritance + Polymorphism)
public class UndergraduateStudent extends Student {

    private String majorTrack;

    public UndergraduateStudent(String studentId, String fullName, String email,
                                String phone, String department, int semester,
                                String majorTrack) {
        super(studentId, fullName, email, phone, department, semester);
        if (majorTrack == null || majorTrack.trim().isEmpty()) {
            this.majorTrack = "General";
        } else {
            this.majorTrack = majorTrack.trim();
        }
    }

    @Override
    public String getStudentType() {
        return "Undergraduate";
    }

    @Override
    public String getAcademicDetails() {
        return "BSc Program | Major: " + majorTrack + " | Semester " + getSemester() + " of 8";
    }

    @Override
    public String getProgramDetail() {
        return majorTrack;
    }

    @Override
    public void setProgramDetail(String detail) {
        this.majorTrack = detail;
    }
}
