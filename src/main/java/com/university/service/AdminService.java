package com.university.service;

import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Department;
import com.university.model.Semester;

public interface AdminService {
    Department createDepartment(String name, String code);
    Course createCourse(String code, String name, int credits, int departmentId);
    Semester createSemester(String name, String startDate, String endDate);
    CourseOffering createCourseOffering(int courseId, int semesterId, int facultyId, int capacity);
}
