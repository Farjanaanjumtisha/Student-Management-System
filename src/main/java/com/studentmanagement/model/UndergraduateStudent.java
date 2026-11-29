package com.studentmanagement.model;

/**
 * Represents an undergraduate student.
 *
 * <p>Demonstrates <b>Inheritance</b> (extends {@link Student} and invokes {@code super(...)})
 * and <b>Polymorphism</b> (overrides {@link #getStudentType()}, {@link #getAcademicDetails()},
 * and {@link #displayStudentInformation()}).
 */
public class UndergraduateStudent extends Student {

    public static final String TYPE_NAME = "Undergraduate";

    private String majorTrack;

    /**
     * Constructs an UndergraduateStudent with all core and undergraduate-specific details.
     */
    public UndergraduateStudent(String studentId, String fullName, String email,
                                String phone, String department, int semester,
                                String majorTrack) {
        super(studentId, fullName, email, phone, department, semester);
        setMajorTrack(majorTrack);
    }

    public String getMajorTrack() {
        return majorTrack;
    }

    public void setMajorTrack(String majorTrack) {
        if (majorTrack == null || majorTrack.trim().isEmpty()) {
            this.majorTrack = "General Track";
        } else {
            this.majorTrack = majorTrack.trim();
        }
    }

    @Override
    public String getStudentType() {
        return TYPE_NAME;
    }

    @Override
    public String getAcademicDetails() {
        return "B.Sc. / Bachelor's Program | Major Track: " + majorTrack
                + " | Semester " + getSemester() + " of 8";
    }

    @Override
    public String getProgramDetail() {
        return getMajorTrack();
    }

    @Override
    public void setProgramDetail(String programDetail) {
        setMajorTrack(programDetail);
    }

    @Override
    public String displayStudentInformation() {
        return super.displayStudentInformation()
                + System.lineSeparator()
                + "Major Track  : " + majorTrack;
    }
}
