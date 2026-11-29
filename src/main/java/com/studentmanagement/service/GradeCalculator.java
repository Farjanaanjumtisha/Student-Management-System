package com.studentmanagement.service;

/**
 * Converts numeric marks (0–100) into a letter grade and grade point.
 *
 * All grading rules are in one place — change them here if your university
 * uses a different scale.
 *
 * Demonstration scale:
 *   80–100 → A+  (4.00)
 *   75–79  → A   (3.75)
 *   70–74  → A-  (3.50)
 *   65–69  → B+  (3.25)
 *   60–64  → B   (3.00)
 *   55–59  → B-  (2.75)
 *   50–54  → C+  (2.50)
 *   45–49  → C   (2.25)
 *   40–44  → D   (2.00)
 *    0–39  → F   (0.00)
 */
public class GradeCalculator {

    // Returns the letter grade for given marks
    public static String getGrade(double marks) {
        if (marks >= 80) return "A+";
        if (marks >= 75) return "A";
        if (marks >= 70) return "A-";
        if (marks >= 65) return "B+";
        if (marks >= 60) return "B";
        if (marks >= 55) return "B-";
        if (marks >= 50) return "C+";
        if (marks >= 45) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    // Returns the grade point for given marks
    public static double getGradePoint(double marks) {
        if (marks >= 80) return 4.00;
        if (marks >= 75) return 3.75;
        if (marks >= 70) return 3.50;
        if (marks >= 65) return 3.25;
        if (marks >= 60) return 3.00;
        if (marks >= 55) return 2.75;
        if (marks >= 50) return 2.50;
        if (marks >= 45) return 2.25;
        if (marks >= 40) return 2.00;
        return 0.00;
    }

    // Convenience: returns "A+ (4.00)" style string for display
    public static String getGradeInfo(double marks) {
        return getGrade(marks) + " (" + String.format("%.2f", getGradePoint(marks)) + ")";
    }

    // Validates that marks are in the allowed range
    public static boolean isValid(double marks) {
        return marks >= 0 && marks <= 100;
    }
}
