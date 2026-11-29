package com.studentmanagement.model;

/**
 * Abstract base class representing a Student in the Student Management System.
 *
 * <p>OOP Concepts Demonstrated:
 * <ul>
 *   <li><b>Abstraction:</b> Declared abstract with abstract methods
 *       ({@link #getStudentType()}, {@link #getAcademicDetails()}) that subclasses must implement.</li>
 *   <li><b>Encapsulation:</b> All fields are {@code private} and accessed through validated
 *       constructors, getters, and setters.</li>
 *   <li><b>Inheritance:</b> Serves as the parent class for concrete student types
 *       ({@link UndergraduateStudent}, {@link PostgraduateStudent}).</li>
 *   <li><b>Polymorphism:</b> Subclasses override {@link #getStudentType()},
 *       {@link #getAcademicDetails()}, and {@link #displayStudentInformation()}.</li>
 * </ul>
 */
public abstract class Student {

    private String studentId;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private int semester;

    /**
     * Constructs a new Student with validated core attributes.
     *
     * @param studentId  unique student identifier
     * @param fullName   student's full name
     * @param email      valid email address
     * @param phone      contact phone number
     * @param department academic department name
     * @param semester   current semester (1 to 12)
     */
    protected Student(String studentId, String fullName, String email,
                      String phone, String department, int semester) {
        setStudentId(studentId);
        setFullName(fullName);
        setEmail(email);
        setPhone(phone);
        setDepartment(department);
        setSemester(semester);
    }

    /**
     * Returns the student category (for example, "Undergraduate" or "Postgraduate").
     * Implemented differently by each subclass to demonstrate polymorphism.
     */
    public abstract String getStudentType();

    /**
     * Returns program-specific academic details for this student.
     * Implemented differently by each subclass to demonstrate polymorphism.
     */
    public abstract String getAcademicDetails();

    /**
     * Returns the program-specific extra attribute value (such as major track or research topic)
     * so storage and forms can persist and display it uniformly.
     */
    public abstract String getProgramDetail();

    /**
     * Updates the program-specific extra attribute value.
     */
    public abstract void setProgramDetail(String programDetail);

    /**
     * Returns a formatted summary of the student's information.
     * Subclasses override this method to append their specialized details.
     */
    public String displayStudentInformation() {
        return String.format(
                "Student ID   : %s%n"
                        + "Full Name    : %s%n"
                        + "Program Type : %s%n"
                        + "Department   : %s%n"
                        + "Semester     : %d%n"
                        + "Email        : %s%n"
                        + "Phone        : %s%n"
                        + "Academic Info: %s",
                studentId, fullName, getStudentType(), department,
                semester, email, phone, getAcademicDetails());
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().contains("@")) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        this.email = email.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        this.phone = phone.trim();
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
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

    @Override
    public String toString() {
        return studentId + " - " + fullName + " (" + getStudentType() + ")";
    }
}
