package com.university.dao;

import com.university.model.Department;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface DepartmentDAO {
    Department createDepartment(Department department, Connection conn) throws SQLException;
    Optional<Department> findById(int id);
    List<Department> findAll();
}
