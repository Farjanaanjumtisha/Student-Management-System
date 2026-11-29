package com.studentmanagement.model;

/**
 * Represents a postgraduate student (e.g., M.Sc. / Master's candidate).
 *
 * <p>Demonstrates <b>Inheritance</b> (extends {@link Student} and invokes {@code super(...)})
 * and <b>Polymorphism</b> (overrides {@link #getStudentType()}, {@link #getAcademicDetails()},
 * and {@link #displayStudentInformation()}).
 */
public class PostgraduateStudent extends Student {

    public static final String TYPE_NAME = "Postgraduate";

    private String researchTopic;

    /**
     * Constructs a PostgraduateStudent with all core and postgraduate-specific details.
     */
    public PostgraduateStudent(String studentId, String fullName, String email,
                               String phone, String department, int semester,
                               String researchTopic) {
        super(studentId, fullName, email, phone, department, semester);
        setResearchTopic(researchTopic);
    }

    public String getResearchTopic() {
        return researchTopic;
    }

    public void setResearchTopic(String researchTopic) {
        if (researchTopic == null || researchTopic.trim().isEmpty()) {
            this.researchTopic = "Thesis / Coursework Track";
        } else {
            this.researchTopic = researchTopic.trim();
        }
    }

    @Override
    public String getStudentType() {
        return TYPE_NAME;
    }

    @Override
    public String getAcademicDetails() {
        return "M.Sc. / Master's Program | Research Area: " + researchTopic
                + " | Semester " + getSemester();
    }

    @Override
    public String getProgramDetail() {
        return getResearchTopic();
    }

    @Override
    public void setProgramDetail(String programDetail) {
        setResearchTopic(programDetail);
    }

    @Override
    public String displayStudentInformation() {
        return super.displayStudentInformation()
                + System.lineSeparator()
                + "Research Area: " + researchTopic;
    }
}
