package com.university.dao;

import com.university.model.CourseOffering;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CourseOfferingDAO {
    CourseOffering createCourseOffering(CourseOffering offering, Connection conn) throws SQLException;
    Optional<CourseOffering> findById(int id);
    Optional<CourseOffering> findByIdForUpdate(int id, Connection conn) throws SQLException;
    List<CourseOffering> findBySemesterId(int semesterId);
}
