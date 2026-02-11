package com.university.dao;

import com.university.model.Semester;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SemesterDAO {
    Semester createSemester(Semester semester, Connection conn) throws SQLException;
    Optional<Semester> findById(int id);
    List<Semester> findAll();
}
