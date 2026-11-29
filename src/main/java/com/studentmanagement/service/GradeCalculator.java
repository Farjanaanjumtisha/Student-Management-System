package com.studentmanagement.service;

// Central place for grading rules and marks validation
public class GradeCalculator {

    public static boolean isValid(double marks) {
        return marks >= 0 && marks <= 100;
    }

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

    public static String getGradeInfo(double marks) {
        return getGrade(marks) + " (" + String.format("%.2f", getGradePoint(marks)) + ")";
    }
}
