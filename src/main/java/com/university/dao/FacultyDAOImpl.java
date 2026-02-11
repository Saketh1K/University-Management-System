package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Department;
import com.university.model.Faculty;
import java.sql.*;
import java.util.Optional;

public class FacultyDAOImpl implements FacultyDAO {

    private DepartmentDAO departmentDAO = new DepartmentDAOImpl();

    @Override
    public Faculty createFaculty(Faculty faculty, Connection conn) throws SQLException {
        String sql = "INSERT INTO faculty (user_id, first_name, last_name, email, department_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, faculty.getUserId());
            stmt.setString(2, faculty.getFirstName());
            stmt.setString(3, faculty.getLastName());
            stmt.setString(4, faculty.getEmail());
            if (faculty.getDepartment() != null) {
                stmt.setInt(5, faculty.getDepartment().getId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating faculty failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    faculty.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating faculty failed, no ID obtained.");
                }
            }
            return faculty;
        }
    }

    @Override
    public Optional<Faculty> findById(int id) {
        String sql = "SELECT * FROM faculty WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToFaculty(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding faculty", e);
        }
        return Optional.empty();
    }

    private Faculty mapResultSetToFaculty(ResultSet rs) throws SQLException {
        Faculty faculty = new Faculty();
        faculty.setId(rs.getInt("id"));
        faculty.setUserId(rs.getInt("user_id"));
        faculty.setFirstName(rs.getString("first_name"));
        faculty.setLastName(rs.getString("last_name"));
        faculty.setEmail(rs.getString("email"));
        
        int deptId = rs.getInt("department_id");
        if (!rs.wasNull()) {
            departmentDAO.findById(deptId).ifPresent(faculty::setDepartment);
        }
        
        return faculty;
    }
}
