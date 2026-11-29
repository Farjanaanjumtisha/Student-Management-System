package com.studentmanagement.util;

import java.util.regex.Pattern;

/**
 * Centralized input validation helpers for student records, academic results, and login forms.
 */
public final class ValidationUtil {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s-]{7,18}$");
    private static final Pattern COURSE_CODE_PATTERN = Pattern.compile("^[A-Za-z]{2,5}[-\\s]?[0-9]{2,4}$");

    private ValidationUtil() {
        // Utility class; prevent instantiation.
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidStudentId(String studentId) {
        return isNotBlank(studentId) && STUDENT_ID_PATTERN.matcher(studentId.trim()).matches();
    }

    public static boolean isValidFullName(String name) {
        return isNotBlank(name) && name.trim().length() >= 2 && name.trim().length() <= 80;
    }

    public static boolean isValidEmail(String email) {
        return isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (!isNotBlank(phone)) {
            return false;
        }
        String cleaned = phone.trim();
        String digitsOnly = cleaned.replaceAll("[^0-9]", "");
        return PHONE_PATTERN.matcher(cleaned).matches() && digitsOnly.length() >= 7 && digitsOnly.length() <= 15;
    }

    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 12;
    }

    public static boolean isValidMarks(double marks) {
        return !Double.isNaN(marks) && !Double.isInfinite(marks) && marks >= 0.0 && marks <= 100.0;
    }

    public static boolean isValidCourseCode(String courseCode) {
        return isNotBlank(courseCode) && COURSE_CODE_PATTERN.matcher(courseCode.trim()).matches();
    }

    /**
     * Validates student form fields and returns a clear error message, or {@code null} if valid.
     */
    public static String validateStudentInput(String studentId, String fullName, String email,
                                              String phone, String department, String semesterText) {
        if (!isValidStudentId(studentId)) {
            return "Student ID must be 3-20 characters (letters, digits, '-' or '_').";
        }
        if (!isValidFullName(fullName)) {
            return "Full name must be between 2 and 80 characters.";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address (e.g., student@university.edu).";
        }
        if (!isValidPhone(phone)) {
            return "Phone number must contain 7 to 15 digits (optional +, spaces, or dashes).";
        }
        if (!isNotBlank(department) || "Select Department".equalsIgnoreCase(department.trim())) {
            return "Please select a department.";
        }
        try {
            int semester = Integer.parseInt(semesterText.trim());
            if (!isValidSemester(semester)) {
                return "Semester must be between 1 and 12.";
            }
        } catch (NumberFormatException ex) {
            return "Semester must be a valid whole number.";
        }
        return null;
    }

    /**
     * Validates result form fields and returns a clear error message, or {@code null} if valid.
     */
    public static String validateResultInput(String studentId, String courseCode, String courseName,
                                             String semesterText, String marksText) {
        if (!isNotBlank(studentId)) {
            return "Student ID is required.";
        }
        if (!isValidCourseCode(courseCode)) {
            return "Course code must look like CSE-201 or MATH101.";
        }
        if (!isNotBlank(courseName) || courseName.trim().length() < 2) {
            return "Course name must be at least 2 characters.";
        }
        try {
            int semester = Integer.parseInt(semesterText.trim());
            if (!isValidSemester(semester)) {
                return "Semester must be between 1 and 12.";
            }
        } catch (NumberFormatException ex) {
            return "Semester must be a valid whole number.";
        }
        try {
            double marks = Double.parseDouble(marksText.trim());
            if (!isValidMarks(marks)) {
                return "Marks must be a number between 0 and 100.";
            }
        } catch (NumberFormatException ex) {
            return "Marks must be a valid number (0 to 100).";
        }
        return null;
    }
}
