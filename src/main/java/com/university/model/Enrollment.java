package com.university.model;

import java.time.LocalDateTime;

public class Enrollment {
    private int id;
    private Student student;
    private CourseOffering courseOffering;
    private LocalDateTime enrollmentDate;
    private EnrollmentStatus status;

    public Enrollment() {}

    public Enrollment(Student student, CourseOffering courseOffering, LocalDateTime enrollmentDate, EnrollmentStatus status) {
        this.student = student;
        this.courseOffering = courseOffering;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public CourseOffering getCourseOffering() { return courseOffering; }
    public void setCourseOffering(CourseOffering courseOffering) { this.courseOffering = courseOffering; }

    public LocalDateTime getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDateTime enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
}
