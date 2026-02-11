package com.university.service;

import com.university.model.CourseOffering;
import com.university.model.Enrollment;
import com.university.model.Grade;
import com.university.model.Student;
import java.util.List;

public interface StudentService {
    Enrollment enrollInCourse(int studentId, int courseOfferingId);
    List<CourseOffering> viewAvailableCourses(int semesterId);
    List<Grade> viewGrades(int studentId);
}
