package com.university.dao;

import com.university.model.Enrollment;
import com.university.model.EnrollmentStatus;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface EnrollmentDAO {
    Enrollment createEnrollment(Enrollment enrollment, Connection conn) throws SQLException;
    Optional<Enrollment> findById(int id);
    List<Enrollment> findByStudentId(int studentId);
    List<Enrollment> findByCourseOfferingId(int courseOfferingId);
    boolean updateStatus(int enrollmentId, EnrollmentStatus status, Connection conn) throws SQLException;
    int countEnrollments(int courseOfferingId, Connection conn) throws SQLException;
}
