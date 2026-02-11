package com.university.dao;

import com.university.model.Grade;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface GradeDAO {
    Grade createGrade(Grade grade, Connection conn) throws SQLException;
    Optional<Grade> findByEnrollmentId(int enrollmentId);
    List<Grade> findByStudentId(int studentId);
}
