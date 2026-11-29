package com.studentmanagement.model;

/**
 * Stores one examination result for one student in one course.
 * Encapsulation: all fields are private, accessed through getters/setters.
 */
public class Result {

    private int    resultId;
    private String studentId;
    private String courseCode;
    private String courseName;
    private int    semester;
    private double marks;
    private String grade;
    private double gradePoint;

    public Result(int resultId, String studentId, String courseCode, String courseName,
                  int semester, double marks, String grade, double gradePoint) {
        this.resultId   = resultId;
        this.studentId  = studentId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester   = semester;
        this.marks      = marks;
        this.grade      = grade;
        this.gradePoint = gradePoint;
    }

    // Getters
    public int    getResultId()   { return resultId; }
    public void   setResultId(int v) { this.resultId = v; }
    public String getStudentId()  { return studentId; }
    public String getCourseCode() { return courseCode; }
    public void   setCourseCode(String v) { this.courseCode = v.toUpperCase(); }
    public String getCourseName() { return courseName; }
    public void   setCourseName(String v) { this.courseName = v; }
    public int    getSemester()   { return semester; }
    public void   setSemester(int v) { this.semester = v; }
    public double getMarks()      { return marks; }
    public void   setMarks(double v) { this.marks = v; }
    public String getGrade()      { return grade; }
    public void   setGrade(String v) { this.grade = v; }
    public double getGradePoint() { return gradePoint; }
    public void   setGradePoint(double v) { this.gradePoint = v; }
}
