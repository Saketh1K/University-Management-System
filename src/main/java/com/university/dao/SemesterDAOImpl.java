package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Semester;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SemesterDAOImpl implements SemesterDAO {

    @Override
    public Semester createSemester(Semester semester, Connection conn) throws SQLException {
        String sql = "INSERT INTO semesters (name, start_date, end_date) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, semester.getName());
            stmt.setDate(2, Date.valueOf(semester.getStartDate()));
            stmt.setDate(3, Date.valueOf(semester.getEndDate()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating semester failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    semester.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating semester failed, no ID obtained.");
                }
            }
            return semester;
        }
    }

    @Override
    public Optional<Semester> findById(int id) {
        String sql = "SELECT * FROM semesters WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSemester(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding semester", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Semester> findAll() {
        List<Semester> semesters = new ArrayList<>();
        String sql = "SELECT * FROM semesters";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                semesters.add(mapResultSetToSemester(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all semesters", e);
        }
        return semesters;
    }

    private Semester mapResultSetToSemester(ResultSet rs) throws SQLException {
        Semester semester = new Semester();
        semester.setId(rs.getInt("id"));
        semester.setName(rs.getString("name"));
        semester.setStartDate(rs.getDate("start_date").toLocalDate());
        semester.setEndDate(rs.getDate("end_date").toLocalDate());
        return semester;
    }
}
