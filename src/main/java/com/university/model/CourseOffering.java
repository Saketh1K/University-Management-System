package com.university.model;

public class CourseOffering {
    private int id;
    private Course course;
    private Semester semester;
    private Faculty faculty;
    private int capacity;

    public CourseOffering() {}

    public CourseOffering(Course course, Semester semester, Faculty faculty, int capacity) {
        this.course = course;
        this.semester = semester;
        this.faculty = faculty;
        this.capacity = capacity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Semester getSemester() { return semester; }
    public void setSemester(Semester semester) { this.semester = semester; }

    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
