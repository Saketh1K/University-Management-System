package com.university.service;

import com.university.config.DatabaseConnection;
import com.university.dao.*;
import com.university.model.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class StudentServiceImpl implements StudentService {

    private CourseOfferingDAO courseOfferingDAO = new CourseOfferingDAOImpl();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAOImpl();
    private StudentDAO studentDAO = new StudentDAOImpl();
    private GradeDAO gradeDAO = new GradeDAOImpl(); // Need to implement findByStudentId in GradeDAO actually

    @Override
    public Enrollment enrollInCourse(int studentId, int courseOfferingId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Lock the Course Offering to prevent race conditions check-then-act
                CourseOffering offering = courseOfferingDAO.findByIdForUpdate(courseOfferingId, conn)
                        .orElseThrow(() -> new IllegalArgumentException("Course Offering not found"));

                // 2. Check Capacity
                int currentEnrollments = enrollmentDAO.countEnrollments(courseOfferingId, conn);
                if (currentEnrollments >= offering.getCapacity()) {
                    throw new IllegalStateException("Course is full");
                }

                // 3. Create Enrollment
                Student student = studentDAO.findById(studentId)
                        .orElseThrow(() -> new IllegalArgumentException("Student not found"));
                
                Enrollment enrollment = new Enrollment(student, offering, java.time.LocalDateTime.now(), EnrollmentStatus.ENROLLED);
                enrollment = enrollmentDAO.createEnrollment(enrollment, conn);
                
                conn.commit();
                return enrollment;
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException("Enrollment failed: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during enrollment", e);
        }
    }

    @Override
    public List<CourseOffering> viewAvailableCourses(int semesterId) {
        return courseOfferingDAO.findBySemesterId(semesterId);
    }

    @Override
    public List<Grade> viewGrades(int studentId) {
        return gradeDAO.findByStudentId(studentId);
    }
}
