package com.university.dao;

import com.university.model.Student;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface StudentDAO {
    Student createStudent(Student student, Connection conn) throws SQLException;
    Optional<Student> findById(int id);
    Optional<Student> findByUserId(int userId);
}
