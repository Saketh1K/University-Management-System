package com.university.service;

import com.university.config.DatabaseConnection;
import com.university.dao.*;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Department;
import com.university.model.Faculty;
import com.university.model.Semester;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class AdminServiceImpl implements AdminService {

    private DepartmentDAO departmentDAO = new DepartmentDAOImpl();
    private CourseDAO courseDAO = new CourseDAOImpl();
    private SemesterDAO semesterDAO = new SemesterDAOImpl();
    private CourseOfferingDAO courseOfferingDAO = new CourseOfferingDAOImpl();
    private FacultyDAO facultyDAO = new FacultyDAOImpl();

    @Override
    public Department createDepartment(String name, String code) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Department dept = new Department(name, code);
            return departmentDAO.createDepartment(dept, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating department", e);
        }
    }

    @Override
    public Course createCourse(String code, String name, int credits, int departmentId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Department dept = departmentDAO.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
            Course course = new Course(code, name, credits, dept);
            return courseDAO.createCourse(course, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating course", e);
        }
    }

    @Override
    public Semester createSemester(String name, String startDate, String endDate) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Semester semester = new Semester(name, LocalDate.parse(startDate), LocalDate.parse(endDate));
            return semesterDAO.createSemester(semester, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating semester", e);
        }
    }

    @Override
    public CourseOffering createCourseOffering(int courseId, int semesterId, int facultyId, int capacity) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Course course = courseDAO.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Course not found"));
            Semester semester = semesterDAO.findById(semesterId)
                    .orElseThrow(() -> new IllegalArgumentException("Semester not found"));
            Faculty faculty = facultyDAO.findById(facultyId)
                    .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

            CourseOffering offering = new CourseOffering(course, semester, faculty, capacity);
            return courseOfferingDAO.createCourseOffering(offering, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating course offering", e);
        }
    }
}
