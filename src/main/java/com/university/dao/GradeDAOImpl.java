package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeDAOImpl implements GradeDAO {

    @Override
    public Grade createGrade(Grade grade, Connection conn) throws SQLException {
        String sql = "INSERT INTO grades (enrollment_id, score, grade_letter) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, grade.getEnrollmentId());
            stmt.setBigDecimal(2, grade.getScore());
            stmt.setString(3, grade.getGradeLetter());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating grade failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    grade.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating grade failed, no ID obtained.");
                }
            }
            return grade;
        }
    }

    @Override
    public Optional<Grade> findByEnrollmentId(int enrollmentId) {
        String sql = "SELECT * FROM grades WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToGrade(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding grade", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Grade> findByStudentId(int studentId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT g.* FROM grades g JOIN enrollments e ON g.enrollment_id = e.id WHERE e.student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    grades.add(mapResultSetToGrade(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding grades by student", e);
        }
        return grades;
    }

    private Grade mapResultSetToGrade(ResultSet rs) throws SQLException {
        Grade grade = new Grade();
        grade.setId(rs.getInt("id"));
        grade.setEnrollmentId(rs.getInt("enrollment_id"));
        grade.setScore(rs.getBigDecimal("score"));
        grade.setGradeLetter(rs.getString("grade_letter"));
        grade.setGradedAt(rs.getTimestamp("graded_at").toLocalDateTime());
        return grade;
    }
}
