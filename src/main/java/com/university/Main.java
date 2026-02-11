package com.university;

import com.university.config.DatabaseConnection;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Department;
import com.university.model.Faculty;
import com.university.model.Role;
import com.university.model.Semester;
import com.university.model.Student;
import com.university.model.User;
import com.university.service.*;
import com.university.util.PasswordUtils;
import com.university.util.SessionManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;

public class Main {

    private static UserService userService = new UserServiceImpl();
    private static AdminService adminService = new AdminServiceImpl();
    private static StudentService studentService = new StudentServiceImpl();
    private static FacultyService facultyService = new FacultyServiceImpl();

    public static void main(String[] args) {
        try {
            System.out.println("Initializing University Management System...");
            
            // 0. Reset DB for demo
            resetDatabase();

            // 1. Admin Login & Setup
            System.out.println("\n--- Admin Setup ---");
            // Seeding initial admin in DB (schema.sql handled this but let's ensure we can login)
            // schema.sql inserts 'admin' with 'admin_hash_placeholder'. We need a real hash.
            // Let's manually upate admin password first or just register a new admin if logic allows?
            // Since schema.sql runs only once, we should rely on code to seed if empty?
            // For simplicity, let's create a "System Setup" routine.

            setupSystemData();

            // 2. Student Registration
            System.out.println("\n--- Student Registration ---");
            Student student1 = new Student();
            student1.setEmail("alice@uni.edu");
            student1.setFirstName("Alice");
            student1.setLastName("Wonderland");
            student1.setDob(java.time.LocalDate.of(2000, 1, 1));
            // Department set later or now? Student registration usually doesn't need dept immediately in some models, but mine does? 
            // My schema says department_id can be null.
            
            student1 = userService.registerStudent(student1, "password123");
            System.out.println("Registered Student: " + student1.getEmail());

            // 3. Login as Student
            System.out.println("\n--- Student Login ---");
            Optional<User> userOpt = userService.login("alice@uni.edu", "password123");
            if (userOpt.isPresent()) {
                SessionManager.login(userOpt.get());
                
                // Enroll in a course
                System.out.println("Enrolling in CS101...");
                // We need to know the course offering ID. Let's assume ID 1 from setup.
                try {
                    studentService.enrollInCourse(student1.getId(), 1);
                    System.out.println("Enrollment Successful!");
                } catch (Exception e) {
                    System.out.println("Enrollment Failed: " + e.getMessage());
                }
                
                SessionManager.logout();
            } else {
                System.out.println("Login Failed");
            }

            // 4. Faculty Grading
            System.out.println("\n--- Faculty Grading ---");
            // Login as faculty (created in setup)
            Optional<User> facultyUser = userService.login("bob@uni.edu", "facultyPass");
            if (facultyUser.isPresent()) {
                SessionManager.login(facultyUser.get());
                // Assign grade
                // Enrollment ID would be 1
                try {
                   facultyService.assignGrade(1, new BigDecimal("95.5"), "A");
                   System.out.println("Grade Assigned.");
                } catch (Exception e) {
                   System.out.println("Grading Failed: " + e.getMessage());
                }
                SessionManager.logout();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.close();
        }
    }

    private static void resetDatabase() {
        // Warning: This is for demo/testing only.
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
             // In real app, don't drop tables. Just clear data.
             stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
             stmt.execute("TRUNCATE TABLE grades");
             stmt.execute("TRUNCATE TABLE enrollments");
             stmt.execute("TRUNCATE TABLE course_offerings");
             stmt.execute("TRUNCATE TABLE courses");
             stmt.execute("TRUNCATE TABLE semesters");
             stmt.execute("TRUNCATE TABLE faculty");
             stmt.execute("TRUNCATE TABLE students");
             stmt.execute("TRUNCATE TABLE users");
             stmt.execute("TRUNCATE TABLE departments");
             stmt.execute("TRUNCATE TABLE audit_logs");
             stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
             System.out.println("Database reset.");
        } catch (Exception e) {
            System.err.println("Database reset failed: " + e.getMessage());
        }
    }

    private static void setupSystemData() {
        // Create Department
        Department csDept = adminService.createDepartment("Computer Science", "CS");
        System.out.println("Created Department: " + csDept.getName());

        // Create Course
        Course cs101 = adminService.createCourse("CS101", "Intro to Java", 4, csDept.getId());
        System.out.println("Created Course: " + cs101.getCode());

        // Create Semester
        Semester sem1 = adminService.createSemester("Fall 2024", "2024-09-01", "2024-12-15");
        System.out.println("Created Semester: " + sem1.getName());

        // Create Faculty
        Faculty bob = new Faculty();
        bob.setFirstName("Bob");
        bob.setLastName("Builder");
        bob.setEmail("bob@uni.edu");
        bob.setDepartment(csDept);
        bob = userService.registerFaculty(bob, "facultyPass");
        System.out.println("Registered Faculty: " + bob.getEmail());

        // Create Course Offering
        CourseOffering offering = adminService.createCourseOffering(cs101.getId(), sem1.getId(), bob.getId(), 50); // Capacity 50
        System.out.println("Created Course Offering ID: " + offering.getId());
    }
}
