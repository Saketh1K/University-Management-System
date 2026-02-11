package com.university.model;

import java.time.LocalDate;

public class Student {
    private int id;
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dob;
    private Department department; // Representing department_id

    public Student() {}

    public Student(int userId, String firstName, String lastName, String email, LocalDate dob, Department department) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dob = dob;
        this.department = department;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
