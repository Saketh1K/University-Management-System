package com.university.dao;

import com.university.config.DatabaseConnection;
import com.university.model.CourseOffering;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseOfferingDAOImpl implements CourseOfferingDAO {

    private CourseDAO courseDAO = new CourseDAOImpl();
    private SemesterDAO semesterDAO = new SemesterDAOImpl();
    private FacultyDAO facultyDAO = new FacultyDAOImpl();

    @Override
    public CourseOffering createCourseOffering(CourseOffering offering, Connection conn) throws SQLException {
        String sql = "INSERT INTO course_offerings (course_id, semester_id, faculty_id, capacity) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, offering.getCourse().getId());
            stmt.setInt(2, offering.getSemester().getId());
            if (offering.getFaculty() != null) {
                stmt.setInt(3, offering.getFaculty().getId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setInt(4, offering.getCapacity());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating course offering failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    offering.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating course offering failed, no ID obtained.");
                }
            }
            return offering;
        }
    }

    @Override
    public Optional<CourseOffering> findById(int id) {
        String sql = "SELECT * FROM course_offerings WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCourseOffering(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding course offering", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<CourseOffering> findByIdForUpdate(int id, Connection conn) throws SQLException {
        String sql = "SELECT * FROM course_offerings WHERE id = ? FOR UPDATE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCourseOffering(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<CourseOffering> findBySemesterId(int semesterId) {
        List<CourseOffering> offerings = new ArrayList<>();
        String sql = "SELECT * FROM course_offerings WHERE semester_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, semesterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    offerings.add(mapResultSetToCourseOffering(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding course offerings by semester", e);
        }
        return offerings;
    }

    private CourseOffering mapResultSetToCourseOffering(ResultSet rs) throws SQLException {
        CourseOffering offering = new CourseOffering();
        offering.setId(rs.getInt("id"));
        offering.setCapacity(rs.getInt("capacity"));
        
        int courseId = rs.getInt("course_id");
        courseDAO.findById(courseId).ifPresent(offering::setCourse);
        
        int semesterId = rs.getInt("semester_id");
        semesterDAO.findById(semesterId).ifPresent(offering::setSemester);
        
        int facultyId = rs.getInt("faculty_id");
        if (!rs.wasNull()) {
            facultyDAO.findById(facultyId).ifPresent(offering::setFaculty);
        }
        
        return offering;
    }
}
