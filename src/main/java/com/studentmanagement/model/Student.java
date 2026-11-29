package com.studentmanagement.model;

// Base class for all students (Abstraction + Encapsulation)
public abstract class Student {

    private String studentId;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private int semester;

    public Student(String studentId, String fullName, String email,
                   String phone, String department, int semester) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
    }

    // Subclasses must implement these methods
    public abstract String getStudentType();
    public abstract String getAcademicDetails();
    public abstract String getProgramDetail();
    public abstract void setProgramDetail(String detail);

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return studentId + " - " + fullName;
    }
}
