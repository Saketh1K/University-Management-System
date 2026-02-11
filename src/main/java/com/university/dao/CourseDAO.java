package com.university.dao;

import com.university.model.Course;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CourseDAO {
    Course createCourse(Course course, Connection conn) throws SQLException;
    Optional<Course> findById(int id);
    List<Course> findAll();
    List<Course> findByDepartmentId(int departmentId);
}
