package com.studentmanagement.service;

import com.studentmanagement.util.ValidationUtil;

/**
 * Centralized Grade Calculation component.
 *
 * <p>All grading rules are kept in this single class so the university's official
 * policy can easily replace this demonstration grading scale without changing UI or database code.
 *
 * <p><b>Demonstration Grading Scale (out of 100 marks):</b>
 * <ul>
 *   <li>80 - 100 : A+ (4.00)</li>
 *   <li>75 - 79  : A  (3.75)</li>
 *   <li>70 - 74  : A- (3.50)</li>
 *   <li>65 - 69  : B+ (3.25)</li>
 *   <li>60 - 64  : B  (3.00)</li>
 *   <li>55 - 59  : B- (2.75)</li>
 *   <li>50 - 54  : C+ (2.50)</li>
 *   <li>45 - 49  : C  (2.25)</li>
 *   <li>40 - 44  : D  (2.00)</li>
 *   <li>0  - 39  : F  (0.00)</li>
 * </ul>
 */
public final class GradeCalculator {

    private GradeCalculator() {
        // Utility class; prevent instantiation.
    }

    /**
     * Immutable value object holding both the letter grade and grade point.
     */
    public static final class GradeEvaluation {
        private final String letterGrade;
        private final double gradePoint;

        public GradeEvaluation(String letterGrade, double gradePoint) {
            this.letterGrade = letterGrade;
            this.gradePoint = gradePoint;
        }

        public String getLetterGrade() {
            return letterGrade;
        }

        public double getGradePoint() {
            return gradePoint;
        }

        public boolean isPassing() {
            return gradePoint > 0.0;
        }
    }

    /**
     * Validates marks and calculates the corresponding letter grade and grade point.
     *
     * @param marks obtained marks in the range [0, 100]
     * @return calculated {@link GradeEvaluation}
     * @throws IllegalArgumentException if marks are outside [0, 100]
     */
    public static GradeEvaluation evaluate(double marks) {
        if (!ValidationUtil.isValidMarks(marks)) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }

        if (marks >= 80.0) {
            return new GradeEvaluation("A+", 4.00);
        } else if (marks >= 75.0) {
            return new GradeEvaluation("A", 3.75);
        } else if (marks >= 70.0) {
            return new GradeEvaluation("A-", 3.50);
        } else if (marks >= 65.0) {
            return new GradeEvaluation("B+", 3.25);
        } else if (marks >= 60.0) {
            return new GradeEvaluation("B", 3.00);
        } else if (marks >= 55.0) {
            return new GradeEvaluation("B-", 2.75);
        } else if (marks >= 50.0) {
            return new GradeEvaluation("C+", 2.50);
        } else if (marks >= 45.0) {
            return new GradeEvaluation("C", 2.25);
        } else if (marks >= 40.0) {
            return new GradeEvaluation("D", 2.00);
        } else {
            return new GradeEvaluation("F", 0.00);
        }
    }

    public static String calculateLetterGrade(double marks) {
        return evaluate(marks).getLetterGrade();
    }

    public static double calculateGradePoint(double marks) {
        return evaluate(marks).getGradePoint();
    }
}
