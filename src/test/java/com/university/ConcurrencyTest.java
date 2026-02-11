package com.university;

import com.university.config.DatabaseConnection;
import com.university.model.*;
import com.university.service.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {

    private static UserService userService = new UserServiceImpl();
    private static AdminService adminService = new AdminServiceImpl();
    private static StudentService studentService = new StudentServiceImpl();
    private static FacultyService facultyService = new FacultyServiceImpl();

    public static void main(String[] args) {
        try {
            System.out.println("Starting Concurrency Test...");
            
            // 1. Reset Database
            resetDatabase();

            // 2. Setup Data (Admin, Dept, Course, Semester, Faculty)
            Department dept = adminService.createDepartment("Concurrency Dept", "CONC");
            Course course = adminService.createCourse("CONC101", "Advanced Locking", 4, dept.getId());
            Semester sem = adminService.createSemester("Test Semester", "2025-01-01", "2025-05-01");
            
            Faculty faculty = new Faculty();
            faculty.setFirstName("Dr.");
            faculty.setLastName("Lock");
            faculty.setEmail("lock@uni.edu");
            faculty.setDepartment(dept);
            faculty = userService.registerFaculty(faculty, "password");

            // 3. Create Course Offering with Capacity 5
            int capacity = 5;
            CourseOffering offering = adminService.createCourseOffering(course.getId(), sem.getId(), faculty.getId(), capacity);
            System.out.println("Created Course Offering with Capacity: " + capacity);

            // 4. Create 50 Students
            int numberOfStudents = 50;
            List<Student> students = new ArrayList<>();
            for (int i = 0; i < numberOfStudents; i++) {
                Student s = new Student();
                s.setFirstName("Student" + i);
                s.setLastName("Test");
                s.setEmail("student" + i + "@test.com");
                s.setDob(java.time.LocalDate.now());
                s.setDepartment(dept);
                students.add(userService.registerStudent(s, "password"));
            }
            System.out.println("Created " + numberOfStudents + " students.");

            // 5. Concurrent Enrollment
            ExecutorService executor = Executors.newFixedThreadPool(numberOfStudents);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failureCount = new AtomicInteger(0);
            List<String> errors = Collections.synchronizedList(new ArrayList<>());

            final int offeringId = offering.getId();

            long startTime = System.currentTimeMillis();

            for (Student s : students) {
                executor.submit(() -> {
                    try {
                        // Simulate user login (set session if needed, but service method takes ID directly)
                        // studentService.enrollInCourse checks nothing about session, relies on ID.
                        // In a real web app, ID comes from session. Here we pass it directly.
                        
                        studentService.enrollInCourse(s.getId(), offeringId);
                        successCount.incrementAndGet();
                        System.out.println("Student " + s.getId() + " enrolled successfully.");
                    } catch (Exception e) {
                        failureCount.incrementAndGet();
                        // errors.add(e.getMessage()); 
                        // Simplify output
                        System.out.println("Student " + s.getId() + " failed: " + e.getMessage());
                    }
                });
            }

            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
            
            long endTime = System.currentTimeMillis();
            System.out.println("\nTest Finished in " + (endTime - startTime) + "ms");
            System.out.println("Successes: " + successCount.get());
            System.out.println("Failures: " + failureCount.get());
            
            // 6. Verification
            int actualEnrollments = facultyService.viewEnrolledStudents(offeringId).size();
            System.out.println("Actual Enrollments in DB: " + actualEnrollments);
            
            if (actualEnrollments == capacity && successCount.get() == capacity) {
                System.out.println("✅ TEST PASSED: Capacity limit respected.");
            } else if (actualEnrollments > capacity) {
                System.out.println("❌ TEST FAILED: Oversubscription occurred! (Race condition)");
            } else {
                System.out.println("⚠️ TEST WARNING: Fewer enrollments than capacity? (Maybe exceptions unrelated to capacity)");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.close();
        }
    }

    private static void resetDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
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
}
