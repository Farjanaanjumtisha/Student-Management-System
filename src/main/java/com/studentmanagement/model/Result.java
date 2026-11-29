package com.studentmanagement.model;

/**
 * Encapsulates an academic examination result for a specific student and course.
 */
public class Result {

    private int resultId;
    private String studentId;
    private String courseCode;
    private String courseName;
    private int semester;
    private double marks;
    private String grade;
    private double gradePoint;

    /**
     * Constructs a Result record with validated fields.
     */
    public Result(int resultId, String studentId, String courseCode, String courseName,
                  int semester, double marks, String grade, double gradePoint) {
        this.resultId = resultId;
        setStudentId(studentId);
        setCourseCode(courseCode);
        setCourseName(courseName);
        setSemester(semester);
        setMarks(marks);
        setGrade(grade);
        setGradePoint(gradePoint);
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required for a result.");
        }
        this.studentId = studentId.trim();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        this.courseCode = courseCode.trim().toUpperCase();
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }
        this.courseName = courseName.trim();
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        if (semester < 1 || semester > 12) {
            throw new IllegalArgumentException("Semester must be between 1 and 12.");
        }
        this.semester = semester;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        if (marks < 0.0 || marks > 100.0) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Grade cannot be empty.");
        }
        this.grade = grade.trim();
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(double gradePoint) {
        if (gradePoint < 0.0 || gradePoint > 4.0) {
            throw new IllegalArgumentException("Grade point must be between 0.0 and 4.0.");
        }
        this.gradePoint = gradePoint;
    }
}
