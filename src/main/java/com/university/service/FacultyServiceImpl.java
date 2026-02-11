package com.university.service;

import com.university.config.DatabaseConnection;
import com.university.dao.*;
import com.university.model.CourseOffering;
import com.university.model.Enrollment;
import com.university.model.Grade;
import com.university.model.Student;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FacultyServiceImpl implements FacultyService {

    private CourseOfferingDAO courseOfferingDAO = new CourseOfferingDAOImpl();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAOImpl();
    private GradeDAO gradeDAO = new GradeDAOImpl();
    private StudentDAO studentDAO = new StudentDAOImpl(); // Need this if Enrollment doesn't fully hydrate Student?
    // EnrollmentDAOImpl maps Student (hydrated), so we can get it from Enrollment.

    @Override
    public List<CourseOffering> viewMyCourseOfferings(int facultyId, int semesterId) {
        // In a real app, CourseOfferingDAO should have findByFacultyAndSemester
        // For now, filtering in memory or adding method to DAO. 
        // Adding helper method in DAO is better, but logical filtering is ok for small scale.
        // Let's rely on basic filtering for speed of implementation.
        return courseOfferingDAO.findBySemesterId(semesterId).stream()
                .filter(c -> c.getFaculty() != null && c.getFaculty().getId() == facultyId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> viewEnrolledStudents(int courseOfferingId) {
        List<Enrollment> enrollments = enrollmentDAO.findByCourseOfferingId(courseOfferingId);
        return enrollments.stream()
                .map(Enrollment::getStudent)
                .collect(Collectors.toList());
    }

    @Override
    public Grade assignGrade(int enrollmentId, BigDecimal score, String gradeLetter) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Grade grade = new Grade(enrollmentId, score, gradeLetter, java.time.LocalDateTime.now());
                grade = gradeDAO.createGrade(grade, conn);
                
                // Optionally update Enrollment status to COMPLETED?
                // enrollmentDAO.updateStatus(enrollmentId, EnrollmentStatus.COMPLETED, conn);
                
                conn.commit();
                return grade;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Assigning grade failed", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during grading", e);
        }
    }
}
