package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Enrollment;
import com.university.model.EnrollmentStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollmentDAOImpl implements EnrollmentDAO {

    private StudentDAO studentDAO = new StudentDAOImpl();
    private CourseOfferingDAO courseOfferingDAO = new CourseOfferingDAOImpl();

    @Override
    public Enrollment createEnrollment(Enrollment enrollment, Connection conn) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_offering_id, status) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, enrollment.getStudent().getId());
            stmt.setInt(2, enrollment.getCourseOffering().getId());
            stmt.setString(3, enrollment.getStatus().name());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating enrollment failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    enrollment.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating enrollment failed, no ID obtained.");
                }
            }
            return enrollment;
        }
    }

    @Override
    public Optional<Enrollment> findById(int id) {
        String sql = "SELECT * FROM enrollments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollment", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Enrollment> findByStudentId(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapResultSetToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollments by student", e);
        }
        return enrollments;
    }

    @Override
    public List<Enrollment> findByCourseOfferingId(int courseOfferingId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE course_offering_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, courseOfferingId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapResultSetToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollments by course offering", e);
        }
        return enrollments;
    }
    
    @Override
    public boolean updateStatus(int enrollmentId, EnrollmentStatus status, Connection conn) throws SQLException {
        String sql = "UPDATE enrollments SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, enrollmentId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public int countEnrollments(int courseOfferingId, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_offering_id = ? AND status = 'ENROLLED'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseOfferingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Enrollment mapResultSetToEnrollment(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(rs.getInt("id"));
        enrollment.setEnrollmentDate(rs.getTimestamp("enrollment_date").toLocalDateTime());
        enrollment.setStatus(EnrollmentStatus.valueOf(rs.getString("status")));
        
        int studentId = rs.getInt("student_id");
        studentDAO.findById(studentId).ifPresent(enrollment::setStudent);
        
        int courseOfferingId = rs.getInt("course_offering_id");
        courseOfferingDAO.findById(courseOfferingId).ifPresent(enrollment::setCourseOffering);
        
        return enrollment;
    }
}
