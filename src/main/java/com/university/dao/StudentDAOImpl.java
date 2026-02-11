package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.Department;
import com.university.model.Student;
import java.sql.*;
import java.util.Optional;

public class StudentDAOImpl implements StudentDAO {

    private DepartmentDAO departmentDAO = new DepartmentDAOImpl();

    @Override
    public Student createStudent(Student student, Connection conn) throws SQLException {
        String sql = "INSERT INTO students (user_id, first_name, last_name, email, dob, department_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getFirstName());
            stmt.setString(3, student.getLastName());
            stmt.setString(4, student.getEmail());
            stmt.setDate(5, java.sql.Date.valueOf(student.getDob()));
            if (student.getDepartment() != null) {
                stmt.setInt(6, student.getDepartment().getId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating student failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating student failed, no ID obtained.");
                }
            }
            return student;
        }
    }

    @Override
    public Optional<Student> findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student", e);
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<Student> findByUserId(int userId) {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student by user id", e);
        }
        return Optional.empty();
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setUserId(rs.getInt("user_id"));
        student.setFirstName(rs.getString("first_name"));
        student.setLastName(rs.getString("last_name"));
        student.setEmail(rs.getString("email"));
        student.setDob(rs.getDate("dob").toLocalDate());
        
        int deptId = rs.getInt("department_id");
        if (!rs.wasNull()) {
            departmentDAO.findById(deptId).ifPresent(student::setDepartment);
        }
        
        return student;
    }
}
