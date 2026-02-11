package com.university.model;

import java.time.LocalDate;

public class Attendance {
    private int id;
    private int enrollmentId;
    private LocalDate date;
    private AttendanceStatus status;

    public Attendance() {}

    public Attendance(int enrollmentId, LocalDate date, AttendanceStatus status) {
        this.enrollmentId = enrollmentId;
        this.date = date;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
}
