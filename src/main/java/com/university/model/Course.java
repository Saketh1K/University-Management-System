package com.university.model;

public class Course {
    private int id;
    private String code;
    private String name;
    private int credits;
    private Department department;

    public Course() {}

    public Course(String code, String name, int credits, Department department) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.department = department;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
