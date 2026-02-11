package com.university.dao;

import com.university.model.Faculty;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface FacultyDAO {
    Faculty createFaculty(Faculty faculty, Connection conn) throws SQLException;
    Optional<Faculty> findById(int id);
}
