package com.university;

import com.university.config.DatabaseConnection;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Department;
import com.university.model.Semester;
import com.university.model.Student;
import com.university.service.AdminService;
import com.university.service.AdminServiceImpl;
import com.university.service.StudentService;
import com.university.service.StudentServiceImpl;
import com.university.service.UserService;
import com.university.service.UserServiceImpl;

import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {

    private static UserService userService = new UserServiceImpl();
    private static AdminService adminService = new AdminServiceImpl();
    private static StudentService studentService = new StudentServiceImpl();

    public static void main(String[] args) {
        try {
            System.out.println("Starting Concurrency Test...");
            resetDatabase();
            
            // Setup: 1 Course with Capacity 10
            Department dept = adminService.createDepartment("Math", "MATH");
            Course course = adminService.createCourse("MATH101", "Calculus", 4, dept.getId());
            Semester sem = adminService.createSemester("Spring 2025", "2025-01-01", "2025-05-01");
            
            int capacity = 10;
            // No faculty for simplicity
            CourseOffering offering = adminService.createCourseOffering(course.getId(), sem.getId(), 0, capacity); // 0 -> Invalid FK if not handled? 
            // My FacultyDAO/CourseOfferingDAO handles null faculty?
            // `stmt.setNull(3, Types.INTEGER)` was used. But `createCourseOffering` takes `int facultyId`.
            // Primitive `int` cannot be null. I should update AdminService to accept Integer or handle 0 as null.
            // For now, I'll create a dummy faculty to avoid FK error if 0 is not null in DB logic (it's not).
            // Actually, in `AdminService.createCourseOffering`, it calls `facultyDAO.findById(facultyId)`. 
            // If I pass 0, findById returns Empty. OR throws exception depending on impl.
            // My `AdminServiceImpl` throws Exception if not found.
            // So checking that... I need to create a faculty.
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // I will rewrite this file with correct logic in a moment.
    // I need to fix AdminService to handle optional faculty or just create one.
}
