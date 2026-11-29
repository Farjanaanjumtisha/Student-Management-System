package com.studentmanagement.model;

// Postgraduate student (Inheritance + Polymorphism)
public class PostgraduateStudent extends Student {

    private String researchTopic;

    public PostgraduateStudent(String studentId, String fullName, String email,
                               String phone, String department, int semester,
                               String researchTopic) {
        super(studentId, fullName, email, phone, department, semester);
        if (researchTopic == null || researchTopic.trim().isEmpty()) {
            this.researchTopic = "Thesis Track";
        } else {
            this.researchTopic = researchTopic.trim();
        }
    }

    @Override
    public String getStudentType() {
        return "Postgraduate";
    }

    @Override
    public String getAcademicDetails() {
        return "MSc Program | Research: " + researchTopic + " | Semester " + getSemester();
    }

    @Override
    public String getProgramDetail() {
        return researchTopic;
    }

    @Override
    public void setProgramDetail(String detail) {
        this.researchTopic = detail;
    }
}
