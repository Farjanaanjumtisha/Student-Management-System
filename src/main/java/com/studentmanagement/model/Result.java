package com.studentmanagement.model;

// Represents one course result for a student
public class Result {

    private int resultId;
    private String studentId;
    private String courseCode;
    private String courseName;
    private int semester;
    private double marks;
    private String grade;
    private double gradePoint;

    public Result(int resultId, String studentId, String courseCode, String courseName,
                  int semester, double marks, String grade, double gradePoint) {
        this.resultId = resultId;
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester = semester;
        this.marks = marks;
        this.grade = grade;
        this.gradePoint = gradePoint;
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

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode.toUpperCase();
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(double gradePoint) {
        this.gradePoint = gradePoint;
    }
}
