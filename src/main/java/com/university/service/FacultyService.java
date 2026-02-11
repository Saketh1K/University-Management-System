package com.university.service;

import com.university.model.CourseOffering;
import com.university.model.Grade;
import com.university.model.Student;
import java.math.BigDecimal;
import java.util.List;

public interface FacultyService {
    List<CourseOffering> viewMyCourseOfferings(int facultyId, int semesterId);
    List<Student> viewEnrolledStudents(int courseOfferingId);
    Grade assignGrade(int enrollmentId, BigDecimal score, String gradeLetter);
}
