package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Attendance;
import com.university.model.AttendanceStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAOImpl implements AttendanceDAO {

    @Override
    public Attendance createAttendance(Attendance attendance, Connection conn) throws SQLException {
        String sql = "INSERT INTO attendance (enrollment_id, date, status) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, attendance.getEnrollmentId());
            stmt.setDate(2, Date.valueOf(attendance.getDate()));
            stmt.setString(3, attendance.getStatus().name());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating attendance failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    attendance.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating attendance failed, no ID obtained.");
                }
            }
            return attendance;
        }
    }

    @Override
    public List<Attendance> findByEnrollmentId(int enrollmentId) {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding attendance", e);
        }
        return records;
    }

    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setId(rs.getInt("id"));
        attendance.setEnrollmentId(rs.getInt("enrollment_id"));
        attendance.setDate(rs.getDate("date").toLocalDate());
        attendance.setStatus(AttendanceStatus.valueOf(rs.getString("status")));
        return attendance;
    }
}
